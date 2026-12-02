package com.janne6565.wichtler.model.admin;

import com.janne6565.wichtler.model.core.RollBlocker;
import jakarta.validation.constraints.NotNull;

public record RollCheckDto(@NotNull Boolean possible, RollBlocker blocker, String blockedMemberName) {}
