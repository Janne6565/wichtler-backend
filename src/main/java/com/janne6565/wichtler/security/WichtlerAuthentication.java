package com.janne6565.wichtler.security;

import java.util.List;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class WichtlerAuthentication extends AbstractAuthenticationToken {

    private final WichtlerPrincipal principal;

    public WichtlerAuthentication(WichtlerPrincipal principal) {
        super(List.of(new SimpleGrantedAuthority("ROLE_" + principal.kind().name())));
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public WichtlerPrincipal getPrincipal() {
        return principal;
    }
}
