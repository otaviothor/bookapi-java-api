package com.bookapi.main.entity;

import com.bookapi.main.enums.FriendshipStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.Getter;

import java.time.Instant;

/** Persistence model for a friend request between two reader accounts. */
@Entity
@Table(name = "friendships")
@Getter
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "addressee_id", nullable = false)
    private User addressee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FriendshipStatus status = FriendshipStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Creates a pending friend request from requester to addressee. */
    public static Friendship request(User requester, User addressee) {
        Friendship friendship = new Friendship();
        friendship.requester = requester;
        friendship.addressee = addressee;
        friendship.status = FriendshipStatus.PENDING;
        return friendship;
    }

    /** Changes a pending request to its accepted or declined state. */
    public void respond(FriendshipStatus status) {
        this.status = status;
    }

    /** Required by JPA when loading a friendship from the database. */
    protected Friendship() {}
}
