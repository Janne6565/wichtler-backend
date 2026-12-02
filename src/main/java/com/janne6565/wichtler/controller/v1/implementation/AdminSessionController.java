package com.janne6565.wichtler.controller.v1.implementation;

import com.janne6565.wichtler.controller.v1.schema.AdminSessionApi;
import com.janne6565.wichtler.model.action.CreateExclusionAction;
import com.janne6565.wichtler.model.action.SessionAction;
import com.janne6565.wichtler.model.admin.AdminSessionDetailDto;
import com.janne6565.wichtler.model.admin.AdminSessionSummaryDto;
import com.janne6565.wichtler.model.admin.OneTimePasswordDto;
import com.janne6565.wichtler.model.admin.RevealedAssignmentDto;
import com.janne6565.wichtler.security.CurrentPrincipal;
import com.janne6565.wichtler.services.core.SessionAdminService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AdminSessionController implements AdminSessionApi {

    private final SessionAdminService service;
    private final CurrentPrincipal currentPrincipal;

    @Override
    public ResponseEntity<List<AdminSessionSummaryDto>> listSessions() {
        return ResponseEntity.ok(service.list(currentPrincipal.get()));
    }

    @Override
    public ResponseEntity<AdminSessionDetailDto> createSession(SessionAction action) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(currentPrincipal.get(), action));
    }

    @Override
    public ResponseEntity<AdminSessionDetailDto> getSession(UUID sessionId) {
        return ResponseEntity.ok(service.get(currentPrincipal.get(), sessionId));
    }

    @Override
    public ResponseEntity<AdminSessionDetailDto> updateSession(UUID sessionId, SessionAction action) {
        return ResponseEntity.ok(service.update(currentPrincipal.get(), sessionId, action));
    }

    @Override
    public ResponseEntity<AdminSessionDetailDto> addExclusion(UUID sessionId, CreateExclusionAction action) {
        return ResponseEntity.ok(service.addExclusion(currentPrincipal.get(), sessionId, action));
    }

    @Override
    public ResponseEntity<AdminSessionDetailDto> removeExclusion(UUID sessionId, UUID exclusionId) {
        return ResponseEntity.ok(service.removeExclusion(currentPrincipal.get(), sessionId, exclusionId));
    }

    @Override
    public ResponseEntity<AdminSessionDetailDto> removeMember(UUID sessionId, UUID memberId) {
        return ResponseEntity.ok(service.removeMember(currentPrincipal.get(), sessionId, memberId));
    }

    @Override
    public ResponseEntity<OneTimePasswordDto> resetMemberPassword(UUID sessionId, UUID memberId) {
        return ResponseEntity.ok(service.resetPassword(currentPrincipal.get(), sessionId, memberId));
    }

    @Override
    public ResponseEntity<AdminSessionDetailDto> rollSession(UUID sessionId) {
        return ResponseEntity.ok(service.roll(currentPrincipal.get(), sessionId));
    }

    @Override
    public ResponseEntity<AdminSessionDetailDto> rerollSession(UUID sessionId) {
        return ResponseEntity.ok(service.reroll(currentPrincipal.get(), sessionId));
    }

    @Override
    public ResponseEntity<List<RevealedAssignmentDto>> revealAssignments(UUID sessionId) {
        return ResponseEntity.ok(service.reveal(currentPrincipal.get(), sessionId));
    }

    @Override
    public ResponseEntity<List<RevealedAssignmentDto>> getAssignments(UUID sessionId) {
        return ResponseEntity.ok(service.assignments(currentPrincipal.get(), sessionId));
    }
}
