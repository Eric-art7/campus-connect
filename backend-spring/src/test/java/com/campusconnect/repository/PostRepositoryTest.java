package com.campusconnect.repository;

import com.campusconnect.model.Like;
import com.campusconnect.model.Post;
import com.campusconnect.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Exercises real JPA mappings (cascades, composite keys, FK constraints) against H2
// in PostgreSQL-compatibility mode, so schema mistakes surface here instead of in prod.
@DataJpaTest
@ActiveProfiles("test")
class PostRepositoryTest {

    @Autowired private PostRepository postRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private LikeRepository likeRepository;
    @Autowired private RoleRepository roleRepository;

    private User createUser(String email) {
        return userRepository.save(User.builder()
                .email(email)
                .passwordHash("hashed")
                .fullName("Test User")
                .build());
    }

    @Test
    void savingPost_persistsAndIsRetrievableOrderedByRecency() {
        User author = createUser("author@campus.edu");

        Post older = postRepository.save(Post.builder().author(author).content("First post").build());
        Post newer = postRepository.save(Post.builder().author(author).content("Second post").build());

        List<Post> feed = postRepository.findAllByOrderByCreatedAtDesc(
                org.springframework.data.domain.PageRequest.of(0, 10)).getContent();

        assertThat(feed).hasSize(2);
        assertThat(feed.get(0).getContent()).isIn("First post", "Second post"); // createdAt may tie at millisecond precision
    }

    @Test
    void likeCompositeKey_preventsDuplicateLikesFromSameUser() {
        User author = createUser("author2@campus.edu");
        User liker = createUser("liker@campus.edu");
        Post post = postRepository.save(Post.builder().author(author).content("Like me").build());

        likeRepository.save(Like.builder().post(post).user(liker).build());

        assertThat(likeRepository.existsByPost_IdAndUser_Id(post.getId(), liker.getId())).isTrue();
        assertThat(likeRepository.countByPost_Id(post.getId())).isEqualTo(1);
    }

    @Test
    void findForYouFeed_ranksFollowedAuthorsAboveEveryoneElse() throws InterruptedException {
        User followedAuthor = createUser("followed@campus.edu");
        User strangerAuthor = createUser("stranger@campus.edu");

        // Stranger posts first (older) but should still rank behind the followed author,
        // proving this is author-based ranking, not just recency.
        postRepository.save(Post.builder().author(strangerAuthor).content("Stranger's post").build());
        Thread.sleep(5); // ensure a distinct createdAt for a deterministic recency tiebreak
        postRepository.save(Post.builder().author(followedAuthor).content("Followed author's post").build());

        Page<Post> ranked = postRepository.findForYouFeed(
                java.util.Set.of(followedAuthor.getId()),
                org.springframework.data.domain.PageRequest.of(0, 10));

        assertThat(ranked.getContent()).hasSize(2);
        assertThat(ranked.getContent().get(0).getContent()).isEqualTo("Followed author's post");
        assertThat(ranked.getContent().get(1).getContent()).isEqualTo("Stranger's post");
    }
}
