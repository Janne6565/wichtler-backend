package com.janne6565.wichtler.controller.v1.schema;

import com.janne6565.wichtler.model.action.JoinAction;
import com.janne6565.wichtler.model.core.AccessTokenDto;
import com.janne6565.wichtler.model.core.InvitePreviewDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/v1/invites")
@Tag(name = "Invites")
public interface InviteApi {

    @GetMapping("/{code}")
    @Operation(operationId = "getInvite", summary = "Preview a round by its invite code")
    @ApiResponse(responseCode = "200", description = "Round found (open or already rolled)")
    @ApiResponse(responseCode = "404", description = "Unknown code")
    ResponseEntity<InvitePreviewDto> getInvite(@PathVariable String code);

    @PostMapping("/{code}/join")
    @Operation(operationId = "joinInvite", summary = "Create a member account in the round and sign in")
    @ApiResponse(responseCode = "201", description = "Joined; refresh cookie set")
    @ApiResponse(responseCode = "409", description = "Name taken or round full")
    @ApiResponse(responseCode = "410", description = "Already rolled; joining is closed")
    ResponseEntity<AccessTokenDto> joinInvite(@PathVariable String code, @Valid @RequestBody JoinAction action);
}
