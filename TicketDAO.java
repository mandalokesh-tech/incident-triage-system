package com.triagesystem.dao;

import com.triagesystem.model.ResolutionNote;
import com.triagesystem.model.Severity;
import com.triagesystem.model.Status;
import com.triagesystem.model.StatusHistory;
import com.triagesystem.model.Ticket;
import com.triagesystem.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for tickets, status_history, and resolution_notes.
 *
 * IMPORTANT: every query below uses PreparedStatement with bound (?)
 * parameters. User-supplied values are NEVER concatenated directly into
 * SQL strings. This is what prevents SQL injection.
 */
public class TicketDAO {

    // ------------------------------------------------------------
    // CREATE
    // ------------------------------------------------------------

    /**
     * Inserts a new ticket and records the initial OPEN status in the
     * audit trail, as a single transaction.
     */
    public int createTicket(Ticket ticket, String createdBy) throws SQLException {
        String insertTicketSql =
            "INSERT INTO tickets (title, description, severity, status) VALUES (?, ?, ?, ?)";
        String insertHistorySql =
            "INSERT INTO status_history (ticket_id, old_status, new_status, changed_by) VALUES (?, NULL, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newTicketId;
                try (PreparedStatement ps = conn.prepareStatement(
                        insertTicketSql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, ticket.getTitle());
                    ps.setString(2, ticket.getDescription());
                    ps.setString(3, ticket.getSeverity().name());
                    ps.setString(4, Status.OPEN.name());
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            newTicketId = rs.getInt(1);
                        } else {
                            throw new SQLException("Failed to retrieve generated ticket ID.");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertHistorySql)) {
                    ps.setInt(1, newTicketId);
                    ps.setString(2, Status.OPEN.name());
                    ps.setString(3, createdBy);
                    ps.executeUpdate();
                }

                conn.commit();
                return newTicketId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ------------------------------------------------------------
    // READ
    // ------------------------------------------------------------

    public Ticket getTicketById(int ticketId) throws SQLException {
        String sql = "SELECT * FROM tickets WHERE ticket_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTicket(rs);
                }
                return null;
            }
        }
    }

    public List<Ticket> getAllTickets() throws SQLException {
        String sql = "SELECT * FROM tickets ORDER BY created_at DESC";
        List<Ticket> tickets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tickets.add(mapRowToTicket(rs));
            }
        }
        return tickets;
    }

    /**
     * Filter/search tickets by severity, status, and/or a created-date range.
     * Any parameter can be null to skip that filter.
     * Builds the WHERE clause dynamically but still binds every value
     * via PreparedStatement — never via string concatenation.
     */
    public List<Ticket> filterTickets(Severity severity, Status status,
                                        LocalDate fromDate, LocalDate toDate) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM tickets WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (severity != null) {
            sql.append(" AND severity = ?");
            params.add(severity.name());
        }
        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status.name());
        }
        if (fromDate != null) {
            sql.append(" AND created_at >= ?");
            params.add(Timestamp.valueOf(fromDate.atStartOfDay()));
        }
        if (toDate != null) {
            sql.append(" AND created_at <= ?");
            params.add(Timestamp.valueOf(toDate.atTime(23, 59, 59)));
        }
        sql.append(" ORDER BY created_at DESC");

        List<Ticket> tickets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapRowToTicket(rs));
                }
            }
        }
        return tickets;
    }

    public List<StatusHistory> getStatusHistory(int ticketId) throws SQLException {
        String sql = "SELECT * FROM status_history WHERE ticket_id = ? ORDER BY changed_at ASC";
        List<StatusHistory> history = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StatusHistory h = new StatusHistory();
                    h.setHistoryId(rs.getInt("history_id"));
                    h.setTicketId(rs.getInt("ticket_id"));
                    h.setOldStatus(rs.getString("old_status"));
                    h.setNewStatus(rs.getString("new_status"));
                    h.setChangedBy(rs.getString("changed_by"));
                    h.setChangedAt(rs.getTimestamp("changed_at").toLocalDateTime());
                    history.add(h);
                }
            }
        }
        return history;
    }

    public List<ResolutionNote> getResolutionNotes(int ticketId) throws SQLException {
        String sql = "SELECT * FROM resolution_notes WHERE ticket_id = ? ORDER BY added_at ASC";
        List<ResolutionNote> notes = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ResolutionNote n = new ResolutionNote();
                    n.setNoteId(rs.getInt("note_id"));
                    n.setTicketId(rs.getInt("ticket_id"));
                    n.setNote(rs.getString("note"));
                    n.setAddedBy(rs.getString("added_by"));
                    n.setAddedAt(rs.getTimestamp("added_at").toLocalDateTime());
                    notes.add(n);
                }
            }
        }
        return notes;
    }

    // ------------------------------------------------------------
    // UPDATE
    // ------------------------------------------------------------

    public void assignTicket(int ticketId, String assignee, String changedBy) throws SQLException {
        updateStatusAndField(ticketId, Status.ASSIGNED, changedBy, conn -> {
            String sql = "UPDATE tickets SET assigned_to = ? WHERE ticket_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, assignee);
                ps.setInt(2, ticketId);
                ps.executeUpdate();
            }
        });
    }

    public void updateStatus(int ticketId, Status newStatus, String changedBy) throws SQLException {
        updateStatusAndField(ticketId, newStatus, changedBy, conn -> { /* no extra field update */ });
    }

    public void closeTicket(int ticketId, String resolutionNote, String closedBy) throws SQLException {
        String insertNoteSql =
            "INSERT INTO resolution_notes (ticket_id, note, added_by) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                doStatusUpdate(conn, ticketId, Status.CLOSED, closedBy);

                try (PreparedStatement ps = conn.prepareStatement(insertNoteSql)) {
                    ps.setInt(1, ticketId);
                    ps.setString(2, resolutionNote);
                    ps.setString(3, closedBy);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ------------------------------------------------------------
    // Internal helpers
    // ------------------------------------------------------------

    @FunctionalInterface
    private interface ExtraUpdate {
        void apply(Connection conn) throws SQLException;
    }

    private void updateStatusAndField(int ticketId, Status newStatus, String changedBy,
                                        ExtraUpdate extra) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                doStatusUpdate(conn, ticketId, newStatus, changedBy);
                extra.apply(conn);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Updates tickets.status and inserts a status_history row in the
     * same connection/transaction. Caller controls commit/rollback.
     */
    private void doStatusUpdate(Connection conn, int ticketId, Status newStatus, String changedBy)
            throws SQLException {
        String currentStatus = null;
        String selectSql = "SELECT status FROM tickets WHERE ticket_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentStatus = rs.getString("status");
                } else {
                    throw new SQLException("Ticket #" + ticketId + " not found.");
                }
            }
        }

        String updateSql = "UPDATE tickets SET status = ? WHERE ticket_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setString(1, newStatus.name());
            ps.setInt(2, ticketId);
            ps.executeUpdate();
        }

        String historySql =
            "INSERT INTO status_history (ticket_id, old_status, new_status, changed_by) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(historySql)) {
            ps.setInt(1, ticketId);
            ps.setString(2, currentStatus);
            ps.setString(3, newStatus.name());
            ps.setString(4, changedBy);
            ps.executeUpdate();
        }
    }

    private Ticket mapRowToTicket(ResultSet rs) throws SQLException {
        Ticket t = new Ticket();
        t.setTicketId(rs.getInt("ticket_id"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setSeverity(Severity.valueOf(rs.getString("severity")));
        t.setStatus(Status.valueOf(rs.getString("status")));
        t.setAssignedTo(rs.getString("assigned_to"));
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        t.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return t;
    }
}
