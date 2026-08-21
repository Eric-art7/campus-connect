package com.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class PostResponse {
    private UUID id;
    private UUID authorId;
    private String authorName;
    private String content;
    private List<String> mediaUrls;
    private long likeCount;
    private long commentCount;
    private boolean likedByMe;
    private boolean savedByMe;
    private boolean followingAuthor;
    private Instant createdAt;
}
