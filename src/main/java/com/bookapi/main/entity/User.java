package com.bookapi.main.entity;

import com.bookapi.main.enums.UserRole;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.Getter;

import java.time.Instant;

/** Persistence model for a reader account and its credential hash. */
@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Getter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 255, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role = UserRole.MEMBER;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Creates an account with the already-hashed password provided by the service. */
    public static User create(String name, String email, String passwordHash) {
        User user = new User();
        user.name = name;
        user.email = email;
        user.passwordHash = passwordHash;
        return user;
    }

    /** Changes the public display name of this account. */
    public void updateName(String name) {
        this.name = name;
    }

    /** Replaces the stored credential with a pre-hashed password. */
    public void updatePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** Required by JPA when loading an account from the database. */
    protected User() {}
}
