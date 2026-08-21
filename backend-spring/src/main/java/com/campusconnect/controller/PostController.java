package com.campusconnect.controller;

import com.campusconnect.dto.*;
import com.campusconnect.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostResponse> create(Authentication auth, @Valid @RequestBody CreatePostRequest request) {
        return ResponseEntity.ok(postService.createPost(auth.getName(), request));
    }

    @GetMapping
    public ResponseEntity<Page<PostResponse>> feed(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(postService.getFeed(auth.getName(), pageable));
    }

    @GetMapping("/for-you")
    public ResponseEntity<Page<PostResponse>> forYouFeed(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(postService.getForYouFeed(auth.getName(), pageable));
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> toggleLike(Authentication auth, @PathVariable UUID postId) {
        postService.toggleLike(auth.getName(), postId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{postId}/save")
    public ResponseEntity<Void> toggleSave(Authentication auth, @PathVariable UUID postId) {
        postService.toggleSave(auth.getName(), postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/saved")
    public ResponseEntity<Page<PostResponse>> savedPosts(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(postService.getSavedPosts(auth.getName(), pageable));
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<CommentResponse> addComment(
            Authentication auth, @PathVariable UUID postId, @Valid @RequestBody CreateCommentRequest request) {
        return ResponseEntity.ok(postService.addComment(auth.getName(), postId, request));
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable UUID postId) {
        return ResponseEntity.ok(postService.getComments(postId));
    }
}
