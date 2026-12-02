package com.janne6565.wichtler.model.core;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Everything the member screens need, in one call. {@code assignment} is null before the roll. */
public record MemberSessionViewDto(
        @NotNull SessionInfoDto session,
        @NotNull MemberSelfDto me,
        @NotNull List<MemberNameDto> members,
        AssignmentDto assignment) {}
