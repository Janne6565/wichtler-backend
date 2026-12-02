package com.janne6565.wichtler.model.action;

import jakarta.validation.constraints.Size;

/** A blank or null wish clears the list. */
public record UpdateWishAction(@Size(max = 400) String wish) {}
