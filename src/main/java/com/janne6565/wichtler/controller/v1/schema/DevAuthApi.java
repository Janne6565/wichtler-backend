package com.janne6565.wichtler.controller.v1.schema;

import com.janne6565.wichtler.model.action.DevAdminLoginAction;
import com.janne6565.wichtler.model.core.AccessTokenDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/** Only exists with {@code wichtler.dev-login.enabled=true} (the dev profile). */
@RequestMapping("/api/v1/auth/dev")
@Tag(name = "Dev")
public interface DevAuthApi {

    @PostMapping("/admin-login")
    @Operation(operationId = "devAdminLogin", summary = "Local development: sign in as an organiser without SSO")
    @ApiResponse(responseCode = "200", description = "Signed in; refresh cookie set")
    ResponseEntity<AccessTokenDto> devAdminLogin(@Valid @RequestBody DevAdminLoginAction action);
}
