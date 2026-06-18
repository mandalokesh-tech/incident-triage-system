package com.triagesystem.app;

import com.triagesystem.dao.TicketDAO;
import com.triagesystem.model.ResolutionNote;
import com.triagesystem.model.Severity;
import com.triagesystem.model.Status;
import com.triagesystem.model.StatusHistory;
import com.triagesystem.model.Ticket;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Command-line entry point for the Incident Triage & Ticketing System.
 *
 * Workflow mirrored: incident creation -> triage -> assignment ->
 * resolution -> closure, with every step logged to status_history.
 */
public class Main {

    private static final TicketDAO dao = new TicketDAO();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println(" Incident Triage & Ticketing System");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1": createTicket(); break;
                    case "2": listAllTickets(); break;
                    case "3": filterTickets(); break;
                    case "4": viewTicketDetail(); break;
                    case "5": assignTicket(); break;
                    case "6": updateStatus(); break;
                    case "7": closeTicket(); break;
                    case "0": running = false; break;
                    default: System.out.println("Invalid choice. Try again.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }

        System.out.println("Goodbye.");
        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Log new incident");
        System.out.println("2. List all tickets");
        System.out.println("3. Filter/search tickets");
        System.out.println("4. View ticket detail (history + notes)");
        System.out.println("5. Assign ticket");
        System.out.println("6. Update ticket status");
        System.out.println("7. Close ticket (with resolution note)");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void createTicket() throws SQLException {
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Description: ");
        String description = scanner.nextLine().trim();
        System.out.print("Severity (P1/P2/P3/P4): ");
        Severity severity = Severity.valueOf(scanner.nextLine().trim().toUpperCase());
        System.out.print("Your name (logged as creator): ");
        String createdBy = scanner.nextLine().trim();

        Ticket ticket = new Ticket(title, description, severity);
        int id = dao.createTicket(ticket, createdBy);
        System.out.println("Ticket created successfully. Ticket ID: #" + id);
    }

    private static void listAllTickets() throws SQLException {
        List<Ticket> tickets = dao.getAllTickets();
        printTicketList(tickets);
    }

    private static void filterTickets() throws SQLException {
        System.out.print("Severity (P1-P4, blank to skip): ");
        String sevInput = scanner.nextLine().trim();
        Severity severity = sevInput.isEmpty() ? null : Severity.valueOf(sevInput.toUpperCase());

        System.out.print("Status (OPEN/ASSIGNED/IN_PROGRESS/RESOLVED/CLOSED, blank to skip): ");
        String statusInput = scanner.nextLine().trim();
        Status status = statusInput.isEmpty() ? null : Status.valueOf(statusInput.toUpperCase());

        System.out.print("From date (YYYY-MM-DD, blank to skip): ");
        LocalDate fromDate = parseDateOrNull(scanner.nextLine().trim());

        System.out.print("To date (YYYY-MM-DD, blank to skip): ");
        LocalDate toDate = parseDateOrNull(scanner.nextLine().trim());

        List<Ticket> tickets = dao.filterTickets(severity, status, fromDate, toDate);
        printTicketList(tickets);
    }

    private static LocalDate parseDateOrNull(String input) {
        if (input.isEmpty()) return null;
        try {
            return LocalDate.parse(input);
        } catch (DateTimeParseException e) {
            System.out.println("Could not parse date '" + input + "', ignoring this filter.");
            return null;
        }
    }

    private static void viewTicketDetail() throws SQLException {
        int id = readTicketId();
        Ticket ticket = dao.getTicketById(id);
        if (ticket == null) {
            System.out.println("Ticket #" + id + " not found.");
            return;
        }

        System.out.println();
        System.out.println("---- Ticket #" + ticket.getTicketId() + " ----");
        System.out.println("Title:       " + ticket.getTitle());
        System.out.println("Description: " + ticket.getDescription());
        System.out.println("Severity:    " + ticket.getSeverity());
        System.out.println("Status:      " + ticket.getStatus());
        System.out.println("Assigned to: " + (ticket.getAssignedTo() == null ? "-" : ticket.getAssignedTo()));
        System.out.println("Created:     " + ticket.getCreatedAt());
        System.out.println("Updated:     " + ticket.getUpdatedAt());

        System.out.println();
        System.out.println("-- Status History --");
        List<StatusHistory> history = dao.getStatusHistory(id);
        if (history.isEmpty()) {
            System.out.println("(none)");
        } else {
            history.forEach(h -> System.out.println("  " + h));
        }

        System.out.println();
        System.out.println("-- Resolution Notes --");
        List<ResolutionNote> notes = dao.getResolutionNotes(id);
        if (notes.isEmpty()) {
            System.out.println("(none)");
        } else {
            notes.forEach(n -> System.out.println("  " + n));
        }
    }

    private static void assignTicket() throws SQLException {
        int id = readTicketId();
        System.out.print("Assign to (name/email): ");
        String assignee = scanner.nextLine().trim();
        System.out.print("Your name (logged as the one performing this action): ");
        String changedBy = scanner.nextLine().trim();

        dao.assignTicket(id, assignee, changedBy);
        System.out.println("Ticket #" + id + " assigned to " + assignee + ".");
    }

    private static void updateStatus() throws SQLException {
        int id = readTicketId();
        System.out.print("New status (OPEN/ASSIGNED/IN_PROGRESS/RESOLVED/CLOSED): ");
        Status newStatus = Status.valueOf(scanner.nextLine().trim().toUpperCase());
        System.out.print("Your name: ");
        String changedBy = scanner.nextLine().trim();

        dao.updateStatus(id, newStatus, changedBy);
        System.out.println("Ticket #" + id + " status updated to " + newStatus + ".");
    }

    private static void closeTicket() throws SQLException {
        int id = readTicketId();
        System.out.print("Resolution note: ");
        String note = scanner.nextLine().trim();
        System.out.print("Your name: ");
        String closedBy = scanner.nextLine().trim();

        dao.closeTicket(id, note, closedBy);
        System.out.println("Ticket #" + id + " closed.");
    }

    private static int readTicketId() {
        System.out.print("Ticket ID: ");
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private static void printTicketList(List<Ticket> tickets) {
        if (tickets.isEmpty()) {
            System.out.println("No tickets found.");
            return;
        }
        System.out.println();
        tickets.forEach(System.out::println);
        System.out.println();
        System.out.println(tickets.size() + " ticket(s) found.");
    }
}
