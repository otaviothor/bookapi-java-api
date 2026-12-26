package com.bookapi.main.repository;

import com.bookapi.main.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/** Provides queries for shelf-entry reviews. */
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByUserBook_Id(Long userBookId);

    /** Returns reviews whose shelf entries are visible to the requesting reader. */
    @Query("""
            select review
            from Review review
            join review.userBook entry
            where entry.user.id = :ownerId
              and (
                  :readerId = :ownerId
                  or entry.visibility = com.bookapi.main.enums.ShelfVisibility.PUBLIC
                  or (
                      entry.visibility = com.bookapi.main.enums.ShelfVisibility.FRIENDS
                      and exists (
                          select friendship.id
                          from Friendship friendship
                          where friendship.status = com.bookapi.main.enums.FriendshipStatus.ACCEPTED
                            and (
                                (friendship.requester.id = :readerId and friendship.addressee.id = :ownerId)
                                or (friendship.requester.id = :ownerId and friendship.addressee.id = :readerId)
                            )
                      )
                  )
              )
            """)
    Page<Review> findVisibleReviews(
            @Param("readerId") Long readerId,
            @Param("ownerId") Long ownerId,
            Pageable pageable
    );
}
