package com.janne6565.wichtler.controller.v1.schema;

import com.janne6565.wichtler.model.action.CreateExclusionAction;
import com.janne6565.wichtler.model.action.SessionAction;
import com.janne6565.wichtler.model.admin.AdminSessionDetailDto;
import com.janne6565.wichtler.model.admin.AdminSessionSummaryDto;
import com.janne6565.wichtler.model.admin.OneTimePasswordDto;
import com.janne6565.wichtler.model.admin.RevealedAssignmentDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/v1/admin/sessions")
@Tag(name = "Admin")
public interface AdminSessionApi {

    @GetMapping
    @Operation(operationId = "listSessions", summary = "The organiser's rounds, newest first")
    @ApiResponse(responseCode = "200", description = "List")
    ResponseEntity<List<AdminSessionSummaryDto>> listSessions();

    @PostMapping
    @Operation(operationId = "createSession", summary = "Create a round with a fresh word code")
    @ApiResponse(responseCode = "201", description = "Created")
    ResponseEntity<AdminSessionDetailDto> createSession(@Valid @RequestBody SessionAction action);

    @GetMapping("/{sessionId}")
    @Operation(operationId = "getSession", summary = "Dashboard data for one round")
    @ApiResponse(responseCode = "200", description = "Round")
    @ApiResponse(responseCode = "404", description = "Not found or not yours")
    ResponseEntity<AdminSessionDetailDto> getSession(@PathVariable UUID sessionId);

    @PutMapping("/{sessionId}")
    @Operation(operationId = "updateSession", summary = "Edit a round's info")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "409", description = "Taking part changed after the roll")
    ResponseEntity<AdminSessionDetailDto> updateSession(@PathVariable UUID sessionId, @Valid @RequestBody SessionAction action);

    @PostMapping("/{sessionId}/exclusions")
    @Operation(operationId = "addExclusion", summary = "These two never draw each other")
    @ApiResponse(responseCode = "200", description = "Added")
    @ApiResponse(responseCode = "409", description = "Already exists, or already rolled")
    ResponseEntity<AdminSessionDetailDto> addExclusion(@PathVariable UUID sessionId, @Valid @RequestBody CreateExclusionAction action);

    @DeleteMapping("/{sessionId}/exclusions/{exclusionId}")
    @Operation(operationId = "removeExclusion", summary = "Remove an exclusion")
    @ApiResponse(responseCode = "200", description = "Removed")
    ResponseEntity<AdminSessionDetailDto> removeExclusion(@PathVariable UUID sessionId, @PathVariable UUID exclusionId);

    @DeleteMapping("/{sessionId}/members/{memberId}")
    @Operation(operationId = "removeMember", summary = "Remove a member before the roll")
    @ApiResponse(responseCode = "200", description = "Removed")
    ResponseEntity<AdminSessionDetailDto> removeMember(@PathVariable UUID sessionId, @PathVariable UUID memberId);

    @PostMapping("/{sessionId}/members/{memberId}/password-reset")
    @Operation(operationId = "resetMemberPassword", summary = "Replace a member's password with a one-time password")
    @ApiResponse(responseCode = "200", description = "The one-time password, shown once")
    ResponseEntity<OneTimePasswordDto> resetMemberPassword(@PathVariable UUID sessionId, @PathVariable UUID memberId);

    @PostMapping("/{sessionId}/roll")
    @Operation(operationId = "rollSession", summary = "Draw the assignments and close the invite link")
    @ApiResponse(responseCode = "200", description = "Rolled")
    @ApiResponse(responseCode = "409", description = "Not possible with these members and exclusions")
    ResponseEntity<AdminSessionDetailDto> rollSession(@PathVariable UUID sessionId);

    @PostMapping("/{sessionId}/reroll")
    @Operation(operationId = "rerollSession", summary = "Draw again; everyone gets a new person")
    @ApiResponse(responseCode = "200", description = "Rolled again")
    ResponseEntity<AdminSessionDetailDto> rerollSession(@PathVariable UUID sessionId);

    @PostMapping("/{sessionId}/reveal")
    @Operation(operationId = "revealAssignments", summary = "Reveal who gives to whom; members are notified, cannot be undone")
    @ApiResponse(responseCode = "200", description = "The assignments")
    ResponseEntity<List<RevealedAssignmentDto>> revealAssignments(@PathVariable UUID sessionId);

    @GetMapping("/{sessionId}/assignments")
    @Operation(operationId = "getAssignments", summary = "The assignments, once revealed")
    @ApiResponse(responseCode = "200", description = "The assignments")
    @ApiResponse(responseCode = "403", description = "Not revealed")
    ResponseEntity<List<RevealedAssignmentDto>> getAssignments(@PathVariable UUID sessionId);
}
