package com.bookapi.main.repository;

import com.bookapi.main.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** Provides database queries for comments on shelf entries. */
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /** Returns one page of comments for a shelf entry in creation order. */
    Page<Comment> findByUserBook_IdOrderByCreatedAtAsc(Long userBookId, Pageable pageable);
}
