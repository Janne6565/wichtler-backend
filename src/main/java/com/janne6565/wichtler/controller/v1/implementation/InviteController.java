package com.janne6565.wichtler.controller.v1.implementation;

import com.janne6565.wichtler.controller.v1.schema.InviteApi;
import com.janne6565.wichtler.model.action.JoinAction;
import com.janne6565.wichtler.model.core.AccessTokenDto;
import com.janne6565.wichtler.model.core.InvitePreviewDto;
import com.janne6565.wichtler.services.auth.AuthService;
import com.janne6565.wichtler.services.core.InviteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class InviteController implements InviteApi {

    private final InviteService inviteService;
    private final AuthService authService;
    private final TokenResponses tokenResponses;

    @Override
    public ResponseEntity<InvitePreviewDto> getInvite(String code) {
        return ResponseEntity.ok(inviteService.preview(code));
    }

    @Override
    public ResponseEntity<AccessTokenDto> joinInvite(String code, JoinAction action) {
        return tokenResponses.of(HttpStatus.CREATED, authService.issue(inviteService.join(code, action)));
    }
}
