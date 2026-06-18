-- ============================================================
-- Sample seed data for demos / testing.
-- Run AFTER schema.sql:
--   mysql -u root -p incident_triage_db < sql/sample_data.sql
-- ============================================================

USE incident_triage_db;

INSERT INTO tickets (title, description, severity, status, assigned_to) VALUES
('Login page returns 500 error', 'Users cannot log in, server throws an internal error on POST /login', 'P1', 'CLOSED', 'priya'),
('Minor UI typo on submit button', 'Submit button says "Sumbit" instead of "Submit"', 'P4', 'OPEN', NULL),
('Payment gateway slow', 'Checkout taking 10+ seconds, some transactions timing out', 'P2', 'IN_PROGRESS', 'rahul'),
('Search results sometimes misordered', 'Relevance sort occasionally inconsistent on repeated queries', 'P3', 'OPEN', NULL),
('Production database high CPU', 'DB server CPU pinned at 95%+, slowing all queries', 'P1', 'ASSIGNED', 'admin');

-- Status history for ticket 1 (full lifecycle: OPEN -> ASSIGNED -> CLOSED)
INSERT INTO status_history (ticket_id, old_status, new_status, changed_by) VALUES
(1, NULL, 'OPEN', 'lokesh'),
(1, 'OPEN', 'ASSIGNED', 'priya'),
(1, 'ASSIGNED', 'CLOSED', 'priya');

INSERT INTO resolution_notes (ticket_id, note, added_by) VALUES
(1, 'Root cause: null pointer in auth middleware when session token expired mid-request. Fixed and deployed hotfix v2.3.1.', 'priya');

-- Status history for ticket 3 (OPEN -> ASSIGNED -> IN_PROGRESS)
INSERT INTO status_history (ticket_id, old_status, new_status, changed_by) VALUES
(3, NULL, 'OPEN', 'lokesh'),
(3, 'OPEN', 'ASSIGNED', 'rahul'),
(3, 'ASSIGNED', 'IN_PROGRESS', 'rahul');

-- Status history for ticket 5
INSERT INTO status_history (ticket_id, old_status, new_status, changed_by) VALUES
(5, NULL, 'OPEN', 'lokesh'),
(5, 'OPEN', 'ASSIGNED', 'admin');
