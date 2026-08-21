package com.campusconnect.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Wraps OpenAI's embeddings endpoint. Used to turn post content into a 1536-dim vector
 * (text-embedding-3-small) so AiService can do real cosine-similarity search via pgvector
 * instead of keyword matching.
 *
 * If OPENAI_API_KEY isn't set, embed() returns null and callers fall back to keyword search —
 * mirrors the same graceful-degradation pattern AiService already uses for chat completions.
 */
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private static final String MODEL = "text-embedding-3-small";
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.openai.api-key:}")
    private String openAiApiKey;

    public float[] embed(String text) {
        if (openAiApiKey == null || openAiApiKey.isBlank() || text == null || text.isBlank()) {
            return null;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(openAiApiKey);

            Map<String, Object> body = Map.of("model", MODEL, "input", text);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                    "https://api.openai.com/v1/embeddings", entity, Map.class);

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");
            @SuppressWarnings("unchecked")
            List<Double> vector = (List<Double>) data.get(0).get("embedding");

            float[] result = new float[vector.size()];
            for (int i = 0; i < vector.size(); i++) {
                result[i] = vector.get(i).floatValue();
            }
            return result;
        } catch (Exception e) {
            // Never let embedding failure block post creation — AI search just falls back to keywords.
            return null;
        }
    }

    // pgvector's text input format: '[0.123,0.456,...]'
    public static String toPgVectorLiteral(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(embedding[i]);
        }
        sb.append(']');
        return sb.toString();
    }
}
