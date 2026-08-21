package com.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AiChatResponse {
    private String answer;
    private List<String> relatedPostIds; // ids of posts found by semantic/keyword search
}
