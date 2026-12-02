package com.janne6565.wichtler.repository;

import com.janne6565.wichtler.entity.ExclusionEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExclusionRepository extends JpaRepository<ExclusionEntity, UUID> {

    List<ExclusionEntity> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);

    boolean existsByMemberAIdAndMemberBId(UUID memberAId, UUID memberBId);
}
