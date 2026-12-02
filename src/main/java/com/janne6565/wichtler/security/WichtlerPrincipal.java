package com.janne6565.wichtler.security;

import com.janne6565.wichtler.model.core.PrincipalKind;
import java.util.UUID;

/**
 * The authenticated caller. For a member {@code sessionId} is the one round the account belongs
 * to; for an organiser it is null, since they may own many.
 */
public record WichtlerPrincipal(PrincipalKind kind, UUID id, UUID sessionId) {

    public boolean isAdmin() {
        return kind == PrincipalKind.ADMIN;
    }
}
