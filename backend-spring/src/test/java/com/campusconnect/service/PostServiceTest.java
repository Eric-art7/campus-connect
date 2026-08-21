package com.campusconnect.service;

import com.campusconnect.dto.CreateCommentRequest;
import com.campusconnect.dto.CreatePostRequest;
import com.campusconnect.dto.CommentResponse;
import com.campusconnect.dto.PostResponse;
import com.campusconnect.model.Like;
import com.campusconnect.model.Post;
import com.campusconnect.model.User;
import com.campusconnect.repository.CommentRepository;
import com.campusconnect.repository.LikeRepository;
import com.campusconnect.repository.PostRepository;
import com.campusconnect.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock private PostRepository postRepository;
    @Mock private CommentRepository commentRepository;
    @Mock private LikeRepository likeRepository;
    @Mock private UserRepository userRepository;
    @Mock private EmbeddingService embeddingService;
    @Mock private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;
    @Mock private com.campusconnect.repository.FollowRepository followRepository;
    @Mock private com.campusconnect.repository.SaveRepository saveRepository;

    private PostService postService;

    private User author;

    @BeforeEach
    void setUp() {
        postService = new PostService(postRepository, commentRepository, likeRepository, userRepository,
                embeddingService, jdbcTemplate, followRepository, saveRepository);
        author = User.builder().id(UUID.randomUUID()).email("ada@campus.edu").fullName("Ada").build();
    }

    @Test
    void createPost_savesPostWithMediaAndReturnsResponse() {
        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(author));
        when(likeRepository.countByPost_Id(any())).thenReturn(0L);
        when(commentRepository.findByPostIdOrderByCreatedAtAsc(any())).thenReturn(List.of());
        when(likeRepository.existsByPost_IdAndUser_Id(any(), any())).thenReturn(false);

        CreatePostRequest request = new CreatePostRequest();
        request.setContent("Anyone up for CS study group tonight?");
        request.setMediaUrls(List.of("https://res.cloudinary.com/demo/image/upload/v1/sample.jpg"));

        PostResponse response = postService.createPost("ada@campus.edu", request);

        assertThat(response.getContent()).isEqualTo("Anyone up for CS study group tonight?");
        assertThat(response.getMediaUrls()).hasSize(1);
        assertThat(response.getAuthorName()).isEqualTo("Ada");
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void toggleLike_addsLikeWhenNotAlreadyLiked() {
        UUID postId = UUID.randomUUID();
        Post post = Post.builder().id(postId).author(author).build();

        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(author));
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(likeRepository.findByPost_IdAndUser_Id(postId, author.getId())).thenReturn(Optional.empty());

        postService.toggleLike("ada@campus.edu", postId);

        verify(likeRepository).save(any(Like.class));
        verify(likeRepository, never()).delete(any());
    }

    @Test
    void toggleLike_removesLikeWhenAlreadyLiked() {
        UUID postId = UUID.randomUUID();
        Post post = Post.builder().id(postId).author(author).build();
        Like existingLike = Like.builder().post(post).user(author).build();

        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(author));
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(likeRepository.findByPost_IdAndUser_Id(postId, author.getId())).thenReturn(Optional.of(existingLike));

        postService.toggleLike("ada@campus.edu", postId);

        verify(likeRepository).delete(existingLike);
        verify(likeRepository, never()).save(any());
    }

    @Test
    void addComment_persistsAndReturnsComment() {
        UUID postId = UUID.randomUUID();
        Post post = Post.builder().id(postId).author(author).build();

        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(author));
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));

        CreateCommentRequest request = new CreateCommentRequest();
        request.setContent("Count me in!");

        CommentResponse response = postService.addComment("ada@campus.edu", postId, request);

        assertThat(response.getContent()).isEqualTo("Count me in!");
        assertThat(response.getAuthorName()).isEqualTo("Ada");
        verify(commentRepository).save(any());
    }

    @Test
    void toggleSave_addsSaveWhenNotAlreadySaved() {
        UUID postId = UUID.randomUUID();
        Post post = Post.builder().id(postId).author(author).build();

        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(author));
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(saveRepository.findByPost_IdAndUser_Id(postId, author.getId())).thenReturn(Optional.empty());

        postService.toggleSave("ada@campus.edu", postId);

        verify(saveRepository).save(any(com.campusconnect.model.Save.class));
        verify(saveRepository, never()).delete(any());
    }

    @Test
    void toggleSave_removesSaveWhenAlreadySaved() {
        UUID postId = UUID.randomUUID();
        Post post = Post.builder().id(postId).author(author).build();
        com.campusconnect.model.Save existingSave = com.campusconnect.model.Save.builder().post(post).user(author).build();

        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(author));
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(saveRepository.findByPost_IdAndUser_Id(postId, author.getId())).thenReturn(Optional.of(existingSave));

        postService.toggleSave("ada@campus.edu", postId);

        verify(saveRepository).delete(existingSave);
        verify(saveRepository, never()).save(any());
    }
}
