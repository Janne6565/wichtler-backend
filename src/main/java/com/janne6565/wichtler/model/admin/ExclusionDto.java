package com.janne6565.wichtler.model.admin;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ExclusionDto(
        @NotNull UUID id,
        @NotNull UUID memberAId,
        @NotNull String memberAName,
        @NotNull UUID memberBId,
        @NotNull String memberBName) {}
