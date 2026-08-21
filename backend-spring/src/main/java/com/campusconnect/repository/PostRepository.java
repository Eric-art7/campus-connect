package com.campusconnect.repository;

import com.campusconnect.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {
    Page<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // "For You" ranking pushed into SQL: posts from followed authors sort first
    // (CASE ... THEN 0 ELSE 1), each group still ordered by recency. Pass a collection
    // containing a placeholder UUID (never a real author id) when the caller follows nobody,
    // rather than an empty collection — keeps the IN-clause behavior unambiguous across
    // Hibernate versions instead of relying on empty-collection handling.
    @Query("SELECT p FROM Post p ORDER BY CASE WHEN p.author.id IN :followedIds THEN 0 ELSE 1 END, p.createdAt DESC")
    Page<Post> findForYouFeed(@Param("followedIds") Collection<UUID> followedIds, Pageable pageable);
}
