-- ReTech database schema (SQLite)
-- Run automatically on startup by DatabaseInitializer. Every statement uses
-- IF NOT EXISTS, so running it again on an existing database changes nothing.
-- Dates are stored as ISO text (yyyy-MM-dd), timestamps as yyyy-MM-dd HH:mm:ss.

CREATE TABLE IF NOT EXISTS users (
    user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT    NOT NULL UNIQUE,
    password_hash TEXT    NOT NULL,
    full_name     TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS customers (
    customer_id TEXT PRIMARY KEY,
    full_name   TEXT NOT NULL,
    email       TEXT NOT NULL,
    phone       TEXT NOT NULL,
    address     TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS spare_parts (
    part_id           TEXT    PRIMARY KEY,
    part_name         TEXT    NOT NULL,
    category          TEXT    NOT NULL,
    compatible_device TEXT    NOT NULL,
    unit_price        REAL    NOT NULL CHECK (unit_price >= 0),
    stock_quantity    INTEGER NOT NULL CHECK (stock_quantity >= 0),
    reorder_level     INTEGER NOT NULL CHECK (reorder_level >= 0)
);

CREATE TABLE IF NOT EXISTS repairs (
    repair_id                 TEXT PRIMARY KEY,
    customer_id               TEXT NOT NULL REFERENCES customers (customer_id),
    device_type               TEXT NOT NULL,
    brand                     TEXT NOT NULL,
    model                     TEXT NOT NULL,
    serial_number             TEXT,
    reported_fault            TEXT NOT NULL,
    received_date             TEXT NOT NULL,
    estimated_completion_date TEXT NOT NULL,
    technician                TEXT NOT NULL,
    estimated_charge          REAL NOT NULL CHECK (estimated_charge >= 0),
    diagnosis                 TEXT,
    service_charge            REAL CHECK (service_charge IS NULL OR service_charge >= 0),
    technician_notes          TEXT,
    status                    TEXT NOT NULL DEFAULT 'Received'
        CHECK (status IN ('Received', 'Diagnosing', 'In Progress',
                          'Ready for Collection', 'Collected', 'Cancelled')),
    CHECK (estimated_completion_date >= received_date)
);

-- One row per part allocated to a repair. unit_price is copied from
-- spare_parts at allocation time so invoices keep the historical price.
CREATE TABLE IF NOT EXISTS repair_parts (
    allocation_id INTEGER PRIMARY KEY AUTOINCREMENT,
    repair_id     TEXT    NOT NULL REFERENCES repairs (repair_id),
    part_id       TEXT    NOT NULL REFERENCES spare_parts (part_id),
    quantity      INTEGER NOT NULL CHECK (quantity > 0),
    unit_price    REAL    NOT NULL CHECK (unit_price >= 0)
);

-- repair_id is UNIQUE, so a repair can never be invoiced/paid twice.
CREATE TABLE IF NOT EXISTS invoices (
    invoice_id     TEXT PRIMARY KEY,
    repair_id      TEXT NOT NULL UNIQUE REFERENCES repairs (repair_id),
    parts_total    REAL NOT NULL CHECK (parts_total >= 0),
    service_charge REAL NOT NULL CHECK (service_charge >= 0),
    grand_total    REAL NOT NULL CHECK (grand_total >= 0),
    payment_method TEXT NOT NULL CHECK (payment_method IN ('Cash', 'Card')),
    amount_paid    REAL NOT NULL,
    change_given   REAL NOT NULL CHECK (change_given >= 0),
    paid_at        TEXT NOT NULL,
    CHECK (amount_paid >= grand_total)
);
