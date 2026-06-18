-- ============================================================
-- Incident Triage & Ticketing System - Database Schema
-- ============================================================
-- Run this once to set up the database before using the app:
--   mysql -u root -p < sql/schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS incident_triage_db;
USE incident_triage_db;

-- ------------------------------------------------------------
-- Table 1: tickets
-- Core ticket record.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tickets (
    ticket_id       INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(150) NOT NULL,
    description     TEXT NOT NULL,
    severity        ENUM('P1', 'P2', 'P3', 'P4') NOT NULL,
    status          ENUM('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    assigned_to     VARCHAR(100) DEFAULT NULL,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Table 2: status_history
-- Full audit trail of every status change for a ticket.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS status_history (
    history_id      INT AUTO_INCREMENT PRIMARY KEY,
    ticket_id       INT NOT NULL,
    old_status      VARCHAR(20) DEFAULT NULL,
    new_status      VARCHAR(20) NOT NULL,
    changed_by      VARCHAR(100) DEFAULT NULL,
    changed_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(ticket_id)
        ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Table 3: resolution_notes
-- Notes describing how/why a ticket was resolved or closed.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS resolution_notes (
    note_id         INT AUTO_INCREMENT PRIMARY KEY,
    ticket_id       INT NOT NULL,
    note            TEXT NOT NULL,
    added_by        VARCHAR(100) DEFAULT NULL,
    added_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notes_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(ticket_id)
        ON DELETE CASCADE
);

-- Helpful indexes for the filter/search feature (severity, status, date range)
CREATE INDEX idx_tickets_severity ON tickets(severity);
CREATE INDEX idx_tickets_status ON tickets(status);
CREATE INDEX idx_tickets_created_at ON tickets(created_at);
