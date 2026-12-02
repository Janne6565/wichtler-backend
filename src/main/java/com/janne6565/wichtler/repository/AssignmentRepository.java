package com.janne6565.wichtler.repository;

import com.janne6565.wichtler.entity.AssignmentEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AssignmentRepository extends JpaRepository<AssignmentEntity, UUID> {

    Optional<AssignmentEntity> findByGiverId(UUID giverId);

    List<AssignmentEntity> findBySessionId(UUID sessionId);

    /**
     * Not clearing the persistence context on purpose: the caller keeps working with the locked
     * session entity afterwards, and clearing would detach it and silently drop its changes.
     */
    @Modifying(flushAutomatically = true)
    @Query("delete from AssignmentEntity a where a.session.id = :sessionId")
    void deleteBySessionId(UUID sessionId);
}
