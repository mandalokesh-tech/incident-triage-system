package com.triagesystem.model;

import java.time.LocalDateTime;

/**
 * Represents one row in the `status_history` audit table —
 * a single status transition for a ticket.
 */
public class StatusHistory {

    private int historyId;
    private int ticketId;
    private String oldStatus;
    private String newStatus;
    private String changedBy;
    private LocalDateTime changedAt;

    public StatusHistory() {
    }

    public StatusHistory(int ticketId, String oldStatus, String newStatus, String changedBy) {
        this.ticketId = ticketId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
    }

    public int getHistoryId() {
        return historyId;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    @Override
    public String toString() {
        return String.format(
            "[%s] %s -> %s (by %s)",
            changedAt,
            oldStatus == null ? "NEW" : oldStatus,
            newStatus,
            changedBy == null ? "system" : changedBy
        );
    }
}
