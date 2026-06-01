package com.example.jobboard.enums;

/**
 * Application status lifecycle:
 *   PENDING → SHORTLIST → HIRED
 *   PENDING → REJECTED
 *   SHORTLIST → REJECTED
 *
 * ACTIVE statuses (block re-application): PENDING, SHORTLIST
 * TERMINAL statuses (allow re-application): HIRED, REJECTED
 */
public enum ApplicationStatus {
    PENDING,
    SHORTLIST,
    HIRED,
    REJECTED;

    /**
     * An application is "active" when it is in a non-terminal status.
     * This is the single definition reused across the entire codebase.
     */
    public boolean isActive() {
        return this == PENDING || this == SHORTLIST;
    }

    /**
     * Returns true if transitioning to the given status is a valid move.
     */
    public boolean canTransitionTo(ApplicationStatus next) {
        return switch (this) {
            case PENDING   -> next == SHORTLIST || next == REJECTED;
            case SHORTLIST -> next == HIRED     || next == REJECTED;
            case HIRED, REJECTED -> false; // terminal — no further transitions
        };
    }
}
