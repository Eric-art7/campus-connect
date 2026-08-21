package com.campusconnect.service;

import com.campusconnect.dto.AiChatResponse;
import com.campusconnect.model.Post;
import com.campusconnect.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Step 1: retrieve relevant posts — pgvector cosine-similarity search when embeddings are
 * available (OPENAI_API_KEY set and the post has been embedded), keyword matching otherwise.
 * Step 2: send prompt + retrieved context to OpenAI chat completions.
 * Step 3: return the answer plus which posts were used as context.
 */
@Service
@RequiredArgsConstructor
public class AiService {

    private final PostRepository postRepository;
    private final EmbeddingService embeddingService;
    private final JdbcTemplate jdbcTemplate;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.openai.api-key:}")
    private String openAiApiKey;

    @Value("${app.openai.model:gpt-4o-mini}")
    private String model;

    private record PostMatch(UUID id, String content) {}

    public AiChatResponse chat(String prompt) {
        List<PostMatch> relevant = retrievePosts(prompt, 5);

        String context = relevant.stream()
                .map(p -> "- " + p.content())
                .collect(Collectors.joining("\n"));

        String answer = callOpenAi(prompt, context);

        List<String> postIds = relevant.stream().map(p -> p.id().toString()).collect(Collectors.toList());
        return new AiChatResponse(answer, postIds);
    }

    private List<PostMatch> retrievePosts(String prompt, int limit) {
        float[] promptEmbedding = embeddingService.embed(prompt);
        if (promptEmbedding != null) {
            List<PostMatch> semanticMatches = semanticSearch(promptEmbedding, limit);
            if (!semanticMatches.isEmpty()) return semanticMatches;
        }
        return keywordSearch(prompt, limit);
    }

    // pgvector cosine-distance search: `<=>` returns distance (0 = identical), so ORDER BY it
    // ascending gives nearest neighbors first. Only considers posts that have been embedded
    // (embedding IS NOT NULL) — posts created before EmbeddingService was wired up, or created
    // while OPENAI_API_KEY was unset, simply won't have one yet.
    private List<PostMatch> semanticSearch(float[] promptEmbedding, int limit) {
        String vectorLiteral = EmbeddingService.toPgVectorLiteral(promptEmbedding);
        try {
            return jdbcTemplate.query(
                    "SELECT id, content FROM posts WHERE embedding IS NOT NULL "
                            + "ORDER BY embedding <=> ?::vector LIMIT ?",
                    (rs, rowNum) -> new PostMatch(UUID.fromString(rs.getString("id")), rs.getString("content")),
                    vectorLiteral, limit);
        } catch (Exception e) {
            // e.g. pgvector extension not installed on this database yet — fall back gracefully
            return List.of();
        }
    }

    // Fallback used when embeddings aren't available yet (no API key, or nothing embedded so far).
    private List<PostMatch> keywordSearch(String prompt, int limit) {
        String[] keywords = prompt.toLowerCase().split("\\s+");
        return postRepository.findAll().stream()
                .filter(p -> p.getContent() != null &&
                        java.util.Arrays.stream(keywords)
                                .anyMatch(k -> k.length() > 2 && p.getContent().toLowerCase().contains(k)))
                .limit(limit)
                .map(p -> new PostMatch(p.getId(), p.getContent()))
                .collect(Collectors.toList());
    }

    private String callOpenAi(String prompt, String context) {
        if (openAiApiKey == null || openAiApiKey.isBlank()) {
            return "AI is not configured yet (set app.openai.api-key). Based on matching posts:\n" + context;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(openAiApiKey);

            String systemPrompt = "You are CampusConnect's assistant. Use the campus posts below as context "
                    + "if relevant, and answer the student's question concisely.\n\nContext posts:\n" + context;

            Map<String, Object> body = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", prompt)
                    )
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                    "https://api.openai.com/v1/chat/completions", entity, Map.class);

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            @SuppressWarnings("unchecked")
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");

        } catch (Exception e) {
            return "AI request failed: " + e.getMessage();
        }
    }
}
