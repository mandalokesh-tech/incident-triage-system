package com.triagesystem.model;

/**
 * Ticket lifecycle status.
 * Flow: OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED -> CLOSED
 */
public enum Status {
    OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED
}
