package com.janne6565.wichtler.entity;

import com.janne6565.wichtler.model.core.SessionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One Wichtel round ("Runde"). Called a session in code to keep it apart from the draw itself. */
@Entity
@Table(name = "wichtel_session")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WichtelSessionEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_id", nullable = false)
    private AdminUserEntity admin;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal budget;

    @Column(name = "gift_date", nullable = false)
    private LocalDate giftDate;

    @Column(name = "gift_time")
    private LocalTime giftTime;

    private String location;

    private String note;

    @Column(name = "invite_code", nullable = false, unique = true)
    private String inviteCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status;

    @Column(name = "admin_participates", nullable = false)
    private boolean adminParticipates;

    @Column(name = "rolled_at")
    private Instant rolledAt;

    @Column(name = "revealed_at")
    private Instant revealedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public WichtelSessionEntity(AdminUserEntity admin, String inviteCode) {
        this.id = UUID.randomUUID();
        this.admin = admin;
        this.inviteCode = inviteCode;
        this.status = SessionStatus.OPEN;
        this.createdAt = Instant.now();
    }
}
