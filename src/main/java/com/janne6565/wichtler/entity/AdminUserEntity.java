package com.janne6565.wichtler.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** An organiser. Signs in through Authentik; never has a password here. */
@Entity
@Table(name = "admin_user")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AdminUserEntity {

    @Id
    private UUID id;

    @Column(name = "oidc_subject", nullable = false, unique = true)
    private String oidcSubject;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "token_version", nullable = false)
    private int tokenVersion;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public AdminUserEntity(String oidcSubject, String displayName) {
        this.id = UUID.randomUUID();
        this.oidcSubject = oidcSubject;
        this.displayName = displayName;
        this.createdAt = Instant.now();
    }
}
