package com.janne6565.wichtler.services.auth;

import com.janne6565.wichtler.entity.AdminUserEntity;
import com.janne6565.wichtler.repository.AdminUserRepository;
import com.janne6565.wichtler.services.core.Names;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Finds or creates the organiser account behind an SSO (or dev) identity. */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAccountService {

    private static final int MAX_NAME = 80;

    private final AdminUserRepository adminUserRepository;

    /** The display name follows the identity provider on every sign-in. */
    @Transactional
    public AdminUserEntity resolve(String subject, String displayName) {
        String name = truncate(Names.clean(displayName).isEmpty() ? "Admin" : Names.clean(displayName));
        return adminUserRepository.findByOidcSubject(subject)
                .map(admin -> {
                    admin.setDisplayName(name);
                    return admin;
                })
                .orElseGet(() -> {
                    log.info("Creating organiser account for subject {}", subject);
                    return adminUserRepository.save(new AdminUserEntity(subject, name));
                });
    }

    private static String truncate(String name) {
        return name.length() <= MAX_NAME ? name : name.substring(0, MAX_NAME);
    }
}
