package com.janne6565.wichtler.controller.v1.schema;

import com.janne6565.wichtler.model.action.ChangePasswordAction;
import com.janne6565.wichtler.model.action.MemberLoginAction;
import com.janne6565.wichtler.model.core.AccessTokenDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/v1/auth")
@Tag(name = "Auth")
public interface AuthApi {

    @PostMapping("/member-login")
    @Operation(operationId = "memberLogin", summary = "Sign in as a member of one round")
    @ApiResponse(responseCode = "200", description = "Signed in; refresh cookie set")
    @ApiResponse(responseCode = "401", description = "Name or password wrong")
    ResponseEntity<AccessTokenDto> memberLogin(@Valid @RequestBody MemberLoginAction action);

    @PostMapping("/refresh")
    @Operation(operationId = "refresh", summary = "Exchange the refresh cookie for a new access token")
    @ApiResponse(responseCode = "200", description = "New access token")
    @ApiResponse(responseCode = "401", description = "No valid refresh cookie")
    ResponseEntity<AccessTokenDto> refresh(
            @Parameter(hidden = true) @CookieValue(name = "wichtler_refresh", required = false) String refreshToken);

    @PostMapping("/logout")
    @Operation(operationId = "logout", summary = "Clear the refresh cookie")
    @ApiResponse(responseCode = "204", description = "Signed out")
    ResponseEntity<Void> logout();

    @PostMapping("/password")
    @Operation(operationId = "changePassword", summary = "Set a new password (required after a reset)")
    @ApiResponse(responseCode = "200", description = "Password changed; new tokens issued")
    @ApiResponse(responseCode = "400", description = "Same as the one-time password, or too short")
    ResponseEntity<AccessTokenDto> changePassword(@Valid @RequestBody ChangePasswordAction action);
}
