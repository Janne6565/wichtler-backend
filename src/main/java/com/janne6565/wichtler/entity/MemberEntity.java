package com.janne6565.wichtler.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A participant of one session. Accounts are session-scoped: the same person in two rounds has
 * two members. The organiser's own seat is a member with {@code admin} set and no password.
 */
@Entity
@Table(name = "member")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private WichtelSessionEntity session;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    /** Case- and whitespace-insensitive form of the name; unique per session. */
    @Column(name = "name_key", nullable = false)
    private String nameKey;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword;

    @Column(name = "token_version", nullable = false)
    private int tokenVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private AdminUserEntity admin;

    private String wish;

    @Column(name = "wish_updated_at")
    private Instant wishUpdatedAt;

    @Column(name = "envelope_opened_at")
    private Instant envelopeOpenedAt;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    public MemberEntity(WichtelSessionEntity session, String displayName, String nameKey) {
        this.id = UUID.randomUUID();
        this.session = session;
        this.displayName = displayName;
        this.nameKey = nameKey;
        this.joinedAt = Instant.now();
    }

    public boolean isOrganiser() {
        return admin != null;
    }

    public void bumpTokenVersion() {
        tokenVersion++;
    }
}
