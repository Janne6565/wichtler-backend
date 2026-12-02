package com.janne6565.wichtler.controller.v1.implementation;

import com.janne6565.wichtler.configuration.WichtlerProperties;
import com.janne6565.wichtler.controller.v1.schema.OAuthApi;
import com.janne6565.wichtler.entity.AdminUserEntity;
import com.janne6565.wichtler.model.exception.OAuthAccessDeniedException;
import com.janne6565.wichtler.services.auth.AuthService;
import com.janne6565.wichtler.services.auth.RefreshCookieFactory;
import com.janne6565.wichtler.services.auth.oauth.AuthentikOAuthService;
import com.janne6565.wichtler.services.auth.oauth.OAuthStateCookieFactory;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * No token ever travels in a URL: the callback sets the refresh cookie and redirects to the admin
 * area, whose normal cookie bootstrap picks the session up. Failures redirect with an error code.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class OAuthController implements OAuthApi {

    private static final String ERROR_NO_ACCESS = "noAccess";
    private static final String ERROR_GENERIC = "failed";

    private final AuthentikOAuthService oAuthService;
    private final AuthService authService;
    private final RefreshCookieFactory refreshCookieFactory;
    private final OAuthStateCookieFactory stateCookieFactory;
    private final WichtlerProperties properties;

    @Override
    public ResponseEntity<Void> authorize() {
        try {
            String state = oAuthService.newState();
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.SET_COOKIE, stateCookieFactory.create(state).toString())
                    .location(URI.create(oAuthService.authorizationUrl(state)))
                    .build();
        } catch (RuntimeException ex) {
            log.warn("Could not start the SSO sign-in: {}", ex.getMessage());
            return redirect(errorUrl(ERROR_GENERIC));
        }
    }

    @Override
    public ResponseEntity<Void> callback(String code, String state, String cookieState) {
        AdminUserEntity admin;
        try {
            admin = oAuthService.handleCallback(code, state, cookieState);
        } catch (OAuthAccessDeniedException ex) {
            log.warn("SSO sign-in denied: {}", ex.getMessage());
            return redirect(errorUrl(ERROR_NO_ACCESS));
        } catch (RuntimeException ex) {
            log.error("SSO callback failed", ex);
            return redirect(errorUrl(ERROR_GENERIC));
        }
        String refreshToken = authService.issue(admin).refreshToken();
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.SET_COOKIE, refreshCookieFactory.create(refreshToken).toString())
                .header(HttpHeaders.SET_COOKIE, stateCookieFactory.clear().toString())
                .location(URI.create(properties.frontendUrl() + "/admin"))
                .build();
    }

    private ResponseEntity<Void> redirect(String location) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.SET_COOKIE, stateCookieFactory.clear().toString())
                .location(URI.create(location))
                .build();
    }

    private String errorUrl(String code) {
        return properties.frontendUrl() + "/admin/login?error=" + code;
    }
}
