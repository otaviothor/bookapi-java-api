package com.bookapi.main.repository;

import com.bookapi.main.entity.Friendship;
import com.bookapi.main.enums.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Provides database queries for friend requests and relationships. */
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    /** Checks whether a friendship record exists for a user pair in either direction. */
    @Query("""
            select case when count(friendship) > 0 then true else false end
            from Friendship friendship
            where (friendship.requester.id = :firstUserId and friendship.addressee.id = :secondUserId)
               or (friendship.requester.id = :secondUserId and friendship.addressee.id = :firstUserId)
            """)
    boolean existsBetweenUsers(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId
    );

    /** Checks whether two readers have an accepted friendship. */
    @Query("""
            select case when count(friendship) > 0 then true else false end
            from Friendship friendship
            where friendship.status = :status
              and (
                  (friendship.requester.id = :firstUserId and friendship.addressee.id = :secondUserId)
                  or (friendship.requester.id = :secondUserId and friendship.addressee.id = :firstUserId)
              )
            """)
    boolean existsBetweenUsersWithStatus(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId,
            @Param("status") FriendshipStatus status
    );

    /** Lists requests addressed to a user with the requested lifecycle status. */
    List<Friendship> findByAddressee_IdAndStatus(Long addresseeId, FriendshipStatus status);

    /** Lists requests sent by a user with the requested lifecycle status. */
    List<Friendship> findByRequester_IdAndStatus(Long requesterId, FriendshipStatus status);

    /** Lists records where the user is either requester or recipient. */
    List<Friendship> findByRequester_IdOrAddressee_Id(Long requesterId, Long addresseeId);
}
