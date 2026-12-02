package com.janne6565.wichtler.model.action;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateExclusionAction(@NotNull UUID memberAId, @NotNull UUID memberBId) {}
