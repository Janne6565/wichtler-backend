package com.janne6565.wichtler.model.admin;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RevealedAssignmentDto(
        @NotNull UUID giverId,
        @NotNull String giverName,
        @NotNull UUID receiverId,
        @NotNull String receiverName) {}
