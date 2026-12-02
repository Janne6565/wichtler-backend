package com.janne6565.wichtler.model.core;

/** Why a session cannot be rolled right now. */
public enum RollBlocker {
    /** Fewer than three members. */
    TOO_FEW,
    /** One member is excluded from everybody else. */
    MEMBER_BLOCKED,
    /** Every member has someone, but the exclusions leave no complete distribution. */
    NO_DISTRIBUTION
}
