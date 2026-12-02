package com.janne6565.wichtler.controller.v1.schema;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Browser navigations, not XHR: both answer with redirects. */
@RequestMapping("/api/v1/auth/oauth/authentik")
@Tag(name = "Organiser SSO")
public interface OAuthApi {

    @GetMapping("/authorize")
    @Operation(operationId = "oauthAuthorize", summary = "Start the Authentik sign-in for organisers")
    @ApiResponse(responseCode = "302", description = "Redirect to Authentik")
    ResponseEntity<Void> authorize();

    @GetMapping("/callback")
    @Operation(operationId = "oauthCallback", summary = "Authentik redirects back here")
    @ApiResponse(responseCode = "302", description = "Redirect to /admin, or to /admin/login with an error")
    ResponseEntity<Void> callback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @Parameter(hidden = true) @CookieValue(name = "wichtler_oauth_state", required = false) String cookieState);
}
