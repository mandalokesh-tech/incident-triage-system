package com.triagesystem.model;

import java.time.LocalDateTime;

/**
 * Represents a single support ticket.
 * Maps directly to a row in the `tickets` table.
 */
public class Ticket {

    private int ticketId;
    private String title;
    private String description;
    private Severity severity;
    private Status status;
    private String assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Ticket() {
    }

    public Ticket(String title, String description, Severity severity) {
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.status = Status.OPEN;
    }

    // ---------- Getters and setters ----------

    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return String.format(
            "#%-4d [%-4s] [%-11s] %-30s assigned_to=%-15s created=%s",
            ticketId,
            severity,
            status,
            title.length() > 30 ? title.substring(0, 27) + "..." : title,
            assignedTo == null ? "-" : assignedTo,
            createdAt
        );
    }
}
