# ReTech – Electronic Device Repair & Service Center Management System

A JavaFX desktop application for a small electronic device repair center. Staff can register customers and
devices, track repairs from intake to collection, manage spare parts stock, allocate parts to repairs,
take payments, print invoices and view reports.

## Demo login

| Username | Password   |
|----------|------------|
| `admin`  | `admin123` |

The demo account is created automatically the first time the application starts. This is a fictional
account for evaluation only; the password is stored as a salted SHA-256 hash, never as plain text.

## Requirements

- **JDK 21 or newer** (`java -version` to check)
- No separate Maven or database installation is needed: the Maven Wrapper (`mvnw`) downloads Maven and all
  dependencies (JavaFX 21, SQLite JDBC), and SQLite is an embedded file database.

## Running the application

From this folder (the one containing `pom.xml`):

```bash
# macOS / Linux
./mvnw clean javafx:run

# Windows
mvnw.cmd clean javafx:run
```

To run from IntelliJ IDEA: open this folder as a Maven project, then run the Maven goal `javafx:run`
(Maven tool window → Plugins → javafx → javafx:run).

## Database setup

No configuration is required.

- The database is a SQLite file, `retech.db`, created in the folder the application is started from.
- On startup `DatabaseInitializer` runs the setup script
  [`src/main/resources/com/retech/retech/db/schema.sql`](src/main/resources/com/retech/retech/db/schema.sql),
  which creates all tables (`CREATE TABLE IF NOT EXISTS`), then seeds the demo login.
- Every connection enables `PRAGMA foreign_keys = ON` so foreign keys are enforced.
- **To reset all data**, close the application and delete `retech.db`; it is recreated on the next start.
- `retech.db` is listed in `.gitignore` so no local data is committed. All sample data used for testing is fictional.

### Tables

| Table          | Purpose                                                          |
|----------------|------------------------------------------------------------------|
| `users`        | Staff logins (username, salted password hash)                    |
| `customers`    | Customer details (`C0001`, …)                                    |
| `spare_parts`  | Parts, price, stock and reorder level (`P0001`, …)               |
| `repairs`      | Device intake, diagnosis, charges and status (`R0001`, …)        |
| `repair_parts` | Parts allocated to a repair, with the price recorded at the time |
| `invoices`     | Payment and invoice per repair (`INV0001`, …), one per repair    |

## Features

| Page                | What it does                                                                                       |
|---------------------|----------------------------------------------------------------------------------------------------|
| Login               | Username/password with validation and error messages, Clear button                                 |
| Dashboard           | Total customers, active repairs, ready for collection, low-stock parts, today's revenue, recent repairs, status pie chart |
| Customers           | Add / update / delete / clear, table with search by ID, name or phone                              |
| Repair Registration | Auto-generated repair ID, customer selection, device and fault details, dates, technician, estimated charge |
| Repair Management   | Search and status filter, diagnosis, final service charge, technician notes, status updates         |
| Parts Allocation    | Allocate parts to an active repair with stock checks, remove allocations, total parts cost          |
| Spare Parts         | Add / update / delete / restock / clear, search, low-stock rows highlighted                         |
| Invoice & Payment   | Grand total, Cash (with change) or Card payment, unique invoice ID, printable invoice, mark as collected |
| Repair History      | All repairs with search, status and date filters, details, allocated parts and saved invoice        |
| Reports             | Date range revenue summary, paid repairs, low-stock report, bar chart of repairs by status          |

## Business rules

- Repair status follows **Received → Diagnosing → In Progress → Ready for Collection → Collected**, one step at a time.
  A repair can be **Cancelled** at any point before it is invoiced; any allocated parts are returned to stock.
- A repair must belong to a registered customer, and its estimated completion date cannot be earlier than the received date.
- Allocating a part reduces stock; removing an allocation (before invoicing) restores it. Allocation is rejected if stock is insufficient.
- A part is **low stock** when its quantity is less than or equal to its reorder level.
- Line total = quantity × recorded unit price. Grand total = sum of line totals + final service charge.
  Prices recorded on allocations are kept even if a part's price changes later.
- Only full payment is accepted. **Cash**: change = amount paid − grand total. **Card**: amount must equal the grand total.
- A repair can only be invoiced once, and can only be marked **Collected** after it has been paid.
- Revenue = sum of paid invoice grand totals (change is not revenue).
- Customers and parts linked to repair records cannot be deleted; parts are restocked instead of recreated.
- Operations that change several tables (part allocation and removal, cancellation, payment) run in database transactions.

## Project structure

```
src/main/java/com/retech/retech/
├── ReTechApplication.java   Entry point: initialises the database, shows the login screen
├── controller/              JavaFX controllers (one per FXML view) and reusable table cells
├── model/                   Data classes and enums (Customer, Repair, RepairStatus, Invoice, ...)
├── dao/                     Database access with JDBC PreparedStatements
├── service/                 Business rules and validation
└── util/                    DB connection, schema setup, navigation, alerts, validation, formatting

src/main/resources/com/retech/retech/
├── view/                    FXML layouts
├── css/style.css            Application stylesheet
└── db/schema.sql            Database setup script
```

The application follows an MVC-style structure: **views** (FXML + CSS) are handled by **controllers**, which
call **services** for business rules; services use **DAOs** for database access and pass **model** objects
between the layers.

## Technologies

Java 21 · JavaFX 21 (FXML, CSS, Charts) · SQLite via `sqlite-jdbc` · Maven

The UI uses the bundled [Inter](https://rsms.me/inter/) font (SIL Open Font License, see
`src/main/resources/com/retech/retech/fonts/Inter-OFL-LICENSE.txt`).
