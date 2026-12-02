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

/** Two members who must not draw each other, in either direction. */
@Entity
@Table(name = "exclusion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExclusionEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private WichtelSessionEntity session;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_a_id", nullable = false)
    private MemberEntity memberA;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_b_id", nullable = false)
    private MemberEntity memberB;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Orders the pair by id so one unordered pair always maps to the same row. */
    public ExclusionEntity(WichtelSessionEntity session, MemberEntity first, MemberEntity second) {
        boolean ordered = first.getId().compareTo(second.getId()) < 0;
        this.id = UUID.randomUUID();
        this.session = session;
        this.memberA = ordered ? first : second;
        this.memberB = ordered ? second : first;
        this.createdAt = Instant.now();
    }
}
