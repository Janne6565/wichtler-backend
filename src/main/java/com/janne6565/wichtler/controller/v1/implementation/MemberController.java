package com.janne6565.wichtler.controller.v1.implementation;

import com.janne6565.wichtler.controller.v1.schema.MemberApi;
import com.janne6565.wichtler.model.action.UpdateWishAction;
import com.janne6565.wichtler.model.core.MemberSessionViewDto;
import com.janne6565.wichtler.security.CurrentPrincipal;
import com.janne6565.wichtler.services.core.MemberService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MemberController implements MemberApi {

    private final MemberService memberService;
    private final CurrentPrincipal currentPrincipal;

    @Override
    public ResponseEntity<MemberSessionViewDto> getMemberView(UUID sessionId) {
        return ResponseEntity.ok(memberService.view(currentPrincipal.get(), sessionId));
    }

    @Override
    public ResponseEntity<Void> updateWish(UUID sessionId, UpdateWishAction action) {
        memberService.updateWish(currentPrincipal.get(), sessionId, action);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> openEnvelope(UUID sessionId) {
        memberService.openEnvelope(currentPrincipal.get(), sessionId);
        return ResponseEntity.noContent().build();
    }
}
