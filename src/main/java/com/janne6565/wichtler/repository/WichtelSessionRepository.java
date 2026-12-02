package com.janne6565.wichtler.repository;

import com.janne6565.wichtler.entity.WichtelSessionEntity;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface WichtelSessionRepository extends JpaRepository<WichtelSessionEntity, UUID> {

    Optional<WichtelSessionEntity> findByInviteCode(String inviteCode);

    boolean existsByInviteCode(String inviteCode);

    List<WichtelSessionEntity> findByAdminIdOrderByCreatedAtDesc(UUID adminId);

    /**
     * Serialises every change to one session's membership and draw: joining, removing, rolling.
     * Without it a join racing a roll could leave a member without an assignment.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from WichtelSessionEntity s where s.id = :id")
    Optional<WichtelSessionEntity> findAndLockById(UUID id);
}
