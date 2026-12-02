package com.janne6565.wichtler.model.core;

public enum SessionStatus {
    /** The invite link works and the organiser can still change members and exclusions. */
    OPEN,
    /** Assignments exist; the invite link is closed. */
    ROLLED
}
