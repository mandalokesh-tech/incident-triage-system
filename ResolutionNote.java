package com.triagesystem.model;

import java.time.LocalDateTime;

/**
 * Represents one row in the `resolution_notes` table —
 * notes describing how/why a ticket was resolved or closed.
 */
public class ResolutionNote {

    private int noteId;
    private int ticketId;
    private String note;
    private String addedBy;
    private LocalDateTime addedAt;

    public ResolutionNote() {
    }

    public ResolutionNote(int ticketId, String note, String addedBy) {
        this.ticketId = ticketId;
        this.note = note;
        this.addedBy = addedBy;
    }

    public int getNoteId() {
        return noteId;
    }

    public void setNoteId(int noteId) {
        this.noteId = noteId;
    }

    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getAddedBy() {
        return addedBy;
    }

    public void setAddedBy(String addedBy) {
        this.addedBy = addedBy;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s", addedAt, addedBy == null ? "unknown" : addedBy, note);
    }
}
