# Incident Triage & Ticketing System

A Java CLI application simulating an IT helpdesk ticketing system, backed
by MySQL via JDBC. Supports logging, assigning, updating, and closing
incidents, with a full audit trail and parameterized queries throughout.

## What it does

- **Ticket lifecycle**: incident creation → triage → assignment →
  resolution → closure, mirroring real support workflows.
- **Severity levels**: P1 (critical) through P4 (low priority).
- **3-table relational schema**: `tickets`, `status_history` (full audit
  trail of every status change), `resolution_notes` (how/why a ticket was
  resolved).
- **JDBC with parameterized queries**: every SQL statement uses
  `PreparedStatement` with bound `?` parameters — no string concatenation
  of user input — to prevent SQL injection.
- **Filter/search**: by severity, status, and/or created-date range.
- **Transactions**: status changes and their audit log entries are written
  atomically (commit/rollback together).

## Project structure

```
incident-triage-system/
├── pom.xml                          # Maven build config
├── sql/
│   ├── schema.sql                   # Creates the 3 tables
│   └── sample_data.sql              # Optional demo data
└── src/main/
    ├── java/com/triagesystem/
    │   ├── model/                   # Ticket, Severity, Status, StatusHistory, ResolutionNote
    │   ├── dao/TicketDAO.java       # All SQL/JDBC logic
    │   ├── util/DBConnection.java  # Connection management
    │   └── app/Main.java           # CLI entry point
    └── resources/
        └── db.properties            # DB connection settings
```

## Setup

**Requirements**: JDK 17+, MySQL 8.0+, Maven 3.6+

### 1. Create the database

```bash
mysql -u root -p < sql/schema.sql
```

This creates the `incident_triage_db` database and all 3 tables.

### 2. Create a dedicated DB user (recommended over using root)

```sql
CREATE USER 'triage_user'@'localhost' IDENTIFIED BY 'TriageApp@123';
GRANT ALL PRIVILEGES ON incident_triage_db.* TO 'triage_user'@'localhost';
FLUSH PRIVILEGES;
```

(Or edit `src/main/resources/db.properties` to use your own credentials.)

### 3. (Optional) Load sample data for demos

```bash
mysql -u root -p incident_triage_db < sql/sample_data.sql
```

### 4. Build and run

```bash
mvn clean package
java -jar target/incident-triage-system.jar
```

`mvn package` downloads the MySQL Connector/J driver automatically and
bundles it into a single runnable jar — no separate classpath setup
needed.

## Sample session

```
1. Log new incident
2. List all tickets
3. Filter/search tickets
4. View ticket detail (history + notes)
5. Assign ticket
6. Update ticket status
7. Close ticket (with resolution note)
0. Exit
Choose an option: 1
Title: Login page returns 500 error
Description: Users cannot log in, server throws an internal error
Severity (P1/P2/P3/P4): P1
Your name (logged as creator): lokesh
Ticket created successfully. Ticket ID: #1
```

## How this was tested

Built and verified in a real Linux + MySQL 8.0 environment before being
handed off:

- **Schema**: `schema.sql` was executed against a live MySQL instance;
  all 3 tables, foreign keys, and indexes were confirmed via `DESCRIBE`.
- **Java compilation**: all source files compile cleanly with `javac`
  against the JDK's `java.sql` API (zero errors, zero warnings).
- **Core SQL logic**: every query used by `TicketDAO` (create, assign,
  status update + audit trail, close + resolution note, filter by
  severity/status/date) was run directly against the live database and
  confirmed to produce correct results.
- **SQL injection protection**: verified directly — a deliberately
  malicious input (`Test'; DROP TABLE tickets; --`) was passed through a
  parameterized query and stored safely as plain text, with the table
  left fully intact.
- **CLI flow**: the compiled app's menu, input handling, and config
  loading were run end-to-end and confirmed to behave correctly,
  including graceful, readable error handling.

**One honest caveat**: this sandbox's network policy blocks Maven Central,
so the final step — running the packaged jar against MySQL using the
*actual* MySQL Connector/J driver — couldn't be executed here. Every piece
of logic the driver depends on (the SQL itself, the JDBC API calls, the
transaction handling) was validated as described above. On a normal
machine with internet access, `mvn clean package && java -jar ...` pulls
the driver automatically and Just Works — but you should do that first
real run yourself and watch the output, both to confirm it and so you
can speak to it confidently if asked.

## Notes for interviews / code review

- `TicketDAO.doStatusUpdate()` is the core method — it reads the current
  status with `SELECT ... FOR UPDATE` (row-level lock), updates it, and
  inserts the audit row, all inside one transaction.
- `filterTickets()` builds its `WHERE` clause dynamically based on which
  filters are non-null, but still binds every value through
  `PreparedStatement.setObject()` — the dynamic part is only which
  clauses are *included*, never raw value insertion.
- `closeTicket()` and `assignTicket()` both go through the same
  `doStatusUpdate()` path to guarantee every status change is logged,
  even ones with side effects (like adding a resolution note).
