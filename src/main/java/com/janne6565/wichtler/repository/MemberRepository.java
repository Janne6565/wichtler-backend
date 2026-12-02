package com.janne6565.wichtler.repository;

import com.janne6565.wichtler.entity.MemberEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<MemberEntity, UUID> {

    List<MemberEntity> findBySessionIdOrderByJoinedAtAsc(UUID sessionId);

    Optional<MemberEntity> findBySessionIdAndNameKey(UUID sessionId, String nameKey);

    Optional<MemberEntity> findBySessionIdAndAdminId(UUID sessionId, UUID adminId);

    boolean existsBySessionIdAndNameKey(UUID sessionId, String nameKey);

    long countBySessionId(UUID sessionId);
}
