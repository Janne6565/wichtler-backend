package com.janne6565.wichtler.model.core;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/** The one assignment a member may see: their own. */
public record AssignmentDto(@NotNull String receiverName, String receiverWish, Instant receiverWishUpdatedAt) {}
