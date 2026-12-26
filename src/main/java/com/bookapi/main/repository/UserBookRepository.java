package com.bookapi.main.repository;

import com.bookapi.main.entity.UserBook;
import com.bookapi.main.enums.ReadingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/** Provides database queries for readers' personal shelf entries. */
public interface UserBookRepository extends JpaRepository<UserBook, Long> {

    /** Finds the shelf entry for a specific reader and book pair. */
    Optional<UserBook> findByUser_IdAndBook_Id(Long userId, Long bookId);

    /** Returns only shelf entries visible to this reader, with optional status filtering. */
    @Query("""
            select entry
            from UserBook entry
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
              and (:status is null or entry.status = :status)
            """)
    Page<UserBook> findVisibleShelf(
            @Param("readerId") Long readerId,
            @Param("ownerId") Long ownerId,
            @Param("status") ReadingStatus status,
            Pageable pageable
    );

    /** Finds one entry only when it is visible to the requesting reader. */
    @Query("""
            select entry
            from UserBook entry
            where entry.id = :entryId
              and (
                  entry.user.id = :readerId
                  or entry.visibility = com.bookapi.main.enums.ShelfVisibility.PUBLIC
                  or (
                      entry.visibility = com.bookapi.main.enums.ShelfVisibility.FRIENDS
                      and exists (
                          select friendship.id
                          from Friendship friendship
                          where friendship.status = com.bookapi.main.enums.FriendshipStatus.ACCEPTED
                            and (
                                (friendship.requester.id = :readerId and friendship.addressee.id = entry.user.id)
                                or (friendship.requester.id = entry.user.id and friendship.addressee.id = :readerId)
                            )
                      )
                  )
              )
            """)
    Optional<UserBook> findVisibleEntry(@Param("readerId") Long readerId, @Param("entryId") Long entryId);
}
