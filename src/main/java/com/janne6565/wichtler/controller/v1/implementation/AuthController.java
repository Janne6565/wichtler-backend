package com.janne6565.wichtler.controller.v1.implementation;

import com.janne6565.wichtler.controller.v1.schema.AuthApi;
import com.janne6565.wichtler.model.action.ChangePasswordAction;
import com.janne6565.wichtler.model.action.MemberLoginAction;
import com.janne6565.wichtler.model.core.AccessTokenDto;
import com.janne6565.wichtler.security.CurrentPrincipal;
import com.janne6565.wichtler.services.auth.AuthService;
import com.janne6565.wichtler.services.auth.RefreshCookieFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final RefreshCookieFactory refreshCookieFactory;
    private final TokenResponses tokenResponses;
    private final CurrentPrincipal currentPrincipal;

    @Override
    public ResponseEntity<AccessTokenDto> memberLogin(MemberLoginAction action) {
        return tokenResponses.of(HttpStatus.OK, authService.memberLogin(action));
    }

    @Override
    public ResponseEntity<AccessTokenDto> refresh(String refreshToken) {
        return ResponseEntity.ok(new AccessTokenDto(authService.refresh(refreshToken)));
    }

    @Override
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, refreshCookieFactory.clear().toString())
                .build();
    }

    @Override
    public ResponseEntity<AccessTokenDto> changePassword(ChangePasswordAction action) {
        return tokenResponses.of(HttpStatus.OK, authService.changePassword(currentPrincipal.get(), action.newPassword()));
    }
}
