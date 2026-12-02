package com.janne6565.wichtler.controller.v1.implementation;

import com.janne6565.wichtler.controller.v1.schema.DevAuthApi;
import com.janne6565.wichtler.model.action.DevAdminLoginAction;
import com.janne6565.wichtler.model.core.AccessTokenDto;
import com.janne6565.wichtler.services.auth.AdminAccountService;
import com.janne6565.wichtler.services.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/** Local development only. Never enabled in a deployed environment. */
@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "wichtler.dev-login.enabled", havingValue = "true")
public class DevAuthController implements DevAuthApi {

    private final AdminAccountService adminAccountService;
    private final AuthService authService;
    private final TokenResponses tokenResponses;

    @Override
    public ResponseEntity<AccessTokenDto> devAdminLogin(DevAdminLoginAction action) {
        var admin = adminAccountService.resolve("dev:" + action.displayName().strip().toLowerCase(), action.displayName());
        return tokenResponses.of(HttpStatus.OK, authService.issue(admin));
    }
}
