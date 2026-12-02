package com.janne6565.wichtler.model.core;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MemberNameDto(@NotNull UUID id, @NotNull String displayName, @NotNull Boolean me) {}
