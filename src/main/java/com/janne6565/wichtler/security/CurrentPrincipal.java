package com.janne6565.wichtler.security;

import com.janne6565.wichtler.model.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Reads the caller from the security context; the filter chain has already authenticated it. */
@Component
public class CurrentPrincipal {

    public WichtlerPrincipal get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof WichtlerAuthentication wichtler) {
            return wichtler.getPrincipal();
        }
        throw new UnauthorizedException("Not signed in");
    }
}
