package com.janne6565.wichtler.model.admin;

import com.janne6565.wichtler.model.core.SessionInfoDto;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AdminSessionDetailDto(
        @NotNull SessionInfoDto session,
        @NotNull String inviteCode,
        @NotNull Boolean adminParticipates,
        @NotNull List<AdminMemberDto> members,
        @NotNull List<ExclusionDto> exclusions,
        @NotNull RollCheckDto rollCheck,
        @NotNull Integer openedCount) {}
