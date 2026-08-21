package com.campusconnect.service;

import com.campusconnect.dto.*;
import com.campusconnect.model.*;
import com.campusconnect.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;
    private final UserRepository userRepository;
    private final EmbeddingService embeddingService;
    private final JdbcTemplate jdbcTemplate;
    private final FollowRepository followRepository;
    private final SaveRepository saveRepository;

    public PostResponse createPost(String authorEmail, CreatePostRequest request) {
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Post post = Post.builder()
                .author(author)
                .content(request.getContent())
                .build();

        if (request.getMediaUrls() != null) {
            request.getMediaUrls().forEach(url ->
                    post.getMedia().add(PostMedia.builder().post(post).url(url).mediaType("IMAGE").build()));
        }

        postRepository.save(post);
        embedAsync(post.getId(), request.getContent());
        return toResponse(post, author.getId());
    }

    // Fire-and-forget-ish: embedding failures (or no API key) must never block the post itself,
    // which is why EmbeddingService.embed() swallows its own errors and returns null on failure.
    // The vector column is written via raw SQL because pgvector's `vector` type has no clean
    // JPA/Hibernate mapping out of the box.
    private void embedAsync(UUID postId, String content) {
        float[] embedding = embeddingService.embed(content);
        if (embedding == null) return;
        jdbcTemplate.update(
                "UPDATE posts SET embedding = ?::vector WHERE id = ?",
                EmbeddingService.toPgVectorLiteral(embedding), postId);
    }

    public Page<PostResponse> getFeed(String requesterEmail, Pageable pageable) {
        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(post -> toResponse(post, requester.getId()));
    }

    // Ranks posts from people you follow above everyone else's, each group still ordered by
    // recency — pushed into a single SQL query (PostRepository.findForYouFeed) rather than
    // sorted in application code, so it scales with the database instead of an in-memory window.
    public Page<PostResponse> getForYouFeed(String requesterEmail, Pageable pageable) {
        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        java.util.Set<UUID> followedIds = followRepository.findByFollower_Id(requester.getId()).stream()
                .map(f -> f.getFollowee().getId())
                .collect(Collectors.toSet());

        // A real author id never collides with this, so "follows nobody" still produces a
        // valid, unambiguous IN-clause instead of relying on empty-collection handling.
        if (followedIds.isEmpty()) {
            followedIds = java.util.Set.of(UUID.randomUUID());
        }

        return postRepository.findForYouFeed(followedIds, pageable)
                .map(post -> toResponse(post, requester.getId()));
    }

    public void toggleLike(String userEmail, UUID postId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        likeRepository.findByPost_IdAndUser_Id(postId, user.getId())
                .ifPresentOrElse(
                        likeRepository::delete,
                        () -> likeRepository.save(Like.builder().post(post).user(user).build())
                );
    }

    public void toggleSave(String userEmail, UUID postId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        saveRepository.findByPost_IdAndUser_Id(postId, user.getId())
                .ifPresentOrElse(
                        saveRepository::delete,
                        () -> saveRepository.save(Save.builder().post(post).user(user).build())
                );
    }

    public Page<PostResponse> getSavedPosts(String userEmail, Pageable pageable) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return saveRepository.findByUser_IdOrderByCreatedAtDesc(user.getId(), pageable)
                .map(save -> toResponse(save.getPost(), user.getId()));
    }

    public CommentResponse addComment(String authorEmail, UUID postId, CreateCommentRequest request) {
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        Comment comment = Comment.builder()
                .post(post)
                .author(author)
                .content(request.getContent())
                .build();
        commentRepository.save(comment);

        return new CommentResponse(comment.getId(), author.getId(), author.getFullName(),
                comment.getContent(), comment.getCreatedAt());
    }

    public List<CommentResponse> getComments(UUID postId) {
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId).stream()
                .map(c -> new CommentResponse(c.getId(), c.getAuthor().getId(), c.getAuthor().getFullName(),
                        c.getContent(), c.getCreatedAt()))
                .collect(Collectors.toList());
    }

    private PostResponse toResponse(Post post, UUID requesterId) {
        long likeCount = likeRepository.countByPost_Id(post.getId());
        long commentCount = commentRepository.findByPostIdOrderByCreatedAtAsc(post.getId()).size();
        boolean likedByMe = likeRepository.existsByPost_IdAndUser_Id(post.getId(), requesterId);
        boolean savedByMe = saveRepository.existsByPost_IdAndUser_Id(post.getId(), requesterId);
        boolean followingAuthor = !post.getAuthor().getId().equals(requesterId)
                && followRepository.existsByFollower_IdAndFollowee_Id(requesterId, post.getAuthor().getId());
        List<String> mediaUrls = post.getMedia().stream().map(PostMedia::getUrl).collect(Collectors.toList());

        return new PostResponse(
                post.getId(),
                post.getAuthor().getId(),
                post.getAuthor().getFullName(),
                post.getContent(),
                mediaUrls,
                likeCount,
                commentCount,
                likedByMe,
                savedByMe,
                followingAuthor,
                post.getCreatedAt()
        );
    }
}
