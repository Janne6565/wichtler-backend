package com.janne6565.wichtler.model.core;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Shown on the invite page before anybody signs in. */
public record InvitePreviewDto(
        @NotNull String inviteCode,
        @NotNull SessionInfoDto session,
        @NotNull List<String> memberNames) {}
