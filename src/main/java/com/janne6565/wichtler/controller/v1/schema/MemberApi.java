package com.janne6565.wichtler.controller.v1.schema;

import com.janne6565.wichtler.model.action.UpdateWishAction;
import com.janne6565.wichtler.model.core.MemberSessionViewDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/** The participant's view of a round. Also used by organisers who take part themselves. */
@RequestMapping("/api/v1/member/sessions/{sessionId}")
@Tag(name = "Member")
public interface MemberApi {

    @GetMapping
    @Operation(operationId = "getMemberView", summary = "Round info, own wish list, members and (after the roll) own assignment")
    @ApiResponse(responseCode = "200", description = "The member view")
    @ApiResponse(responseCode = "403", description = "A new password must be set first")
    ResponseEntity<MemberSessionViewDto> getMemberView(@PathVariable UUID sessionId);

    @PutMapping("/wish")
    @Operation(operationId = "updateWish", summary = "Save the own wish list")
    @ApiResponse(responseCode = "204", description = "Saved")
    ResponseEntity<Void> updateWish(@PathVariable UUID sessionId, @Valid @RequestBody UpdateWishAction action);

    @PostMapping("/envelope")
    @Operation(operationId = "openEnvelope", summary = "Record that the member opened their envelope")
    @ApiResponse(responseCode = "204", description = "Recorded")
    @ApiResponse(responseCode = "409", description = "Not rolled yet")
    ResponseEntity<Void> openEnvelope(@PathVariable UUID sessionId);
}
