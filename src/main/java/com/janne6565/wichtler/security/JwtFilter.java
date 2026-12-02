package com.janne6565.wichtler.security;

import com.janne6565.wichtler.model.core.TokenType;
import com.janne6565.wichtler.services.auth.PrincipalResolver;
import com.janne6565.wichtler.services.auth.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Resolves {@code Authorization: Bearer} into a principal. Only access tokens count, and only
 * while their version matches the account's: a password reset or removal ends every session.
 */
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;
    private final PrincipalResolver principalResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER)) {
            jwtService.parse(header.substring(BEARER.length()), TokenType.ACCESS)
                    .flatMap(principalResolver::resolve)
                    .ifPresent(principal -> SecurityContextHolder.getContext()
                            .setAuthentication(new WichtlerAuthentication(principal)));
        }
        chain.doFilter(request, response);
    }
}
