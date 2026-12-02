package com.janne6565.wichtler.repository;

import com.janne6565.wichtler.entity.AdminUserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminUserRepository extends JpaRepository<AdminUserEntity, UUID> {

    Optional<AdminUserEntity> findByOidcSubject(String oidcSubject);
}
