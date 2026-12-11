-- Assignment 5: Hostel Management Database
-- Target: SQLite 3.39+ (run with run_hostel_management.py)

-- Each table stores one entity or relationship. Room numbers are unique within
-- a hostel; allocations link students to rooms instead of repeating details.
CREATE TABLE IF NOT EXISTS hostels (
    hostel_id   INTEGER PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    address     VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS rooms (
    room_id     INTEGER PRIMARY KEY,
    hostel_id   INTEGER NOT NULL REFERENCES hostels(hostel_id) ON DELETE CASCADE,
    room_number VARCHAR(10) NOT NULL,
    room_type   VARCHAR(20) NOT NULL CHECK (room_type IN ('single', 'double', 'dormitory')),
    capacity    INTEGER NOT NULL CHECK (capacity > 0),
    monthly_fee NUMERIC(8, 2) NOT NULL CHECK (monthly_fee >= 0),
    UNIQUE (hostel_id, room_number)
);

CREATE TABLE IF NOT EXISTS students (
    student_id    INTEGER PRIMARY KEY,
    first_name    VARCHAR(60) NOT NULL,
    last_name     VARCHAR(60) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    phone         VARCHAR(25),
    admission_date DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS allocations (
    allocation_id INTEGER PRIMARY KEY,
    student_id    INTEGER NOT NULL REFERENCES students(student_id) ON DELETE CASCADE,
    room_id       INTEGER NOT NULL REFERENCES rooms(room_id) ON DELETE CASCADE,
    start_date    DATE NOT NULL,
    end_date      DATE,
    status        VARCHAR(12) NOT NULL CHECK (status IN ('active', 'ended')),
    CHECK (end_date IS NULL OR end_date >= start_date),
    CHECK ((status = 'active' AND end_date IS NULL) OR status = 'ended')
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id    INTEGER PRIMARY KEY,
    allocation_id INTEGER NOT NULL REFERENCES allocations(allocation_id) ON DELETE CASCADE,
    amount        NUMERIC(8, 2) NOT NULL CHECK (amount > 0),
    paid_on       DATE NOT NULL,
    status        VARCHAR(12) NOT NULL CHECK (status IN ('paid', 'pending', 'refunded'))
);

CREATE TABLE IF NOT EXISTS maintenance_requests (
    request_id   INTEGER PRIMARY KEY,
    room_id      INTEGER NOT NULL REFERENCES rooms(room_id) ON DELETE CASCADE,
    description  VARCHAR(300) NOT NULL,
    status       VARCHAR(12) NOT NULL CHECK (status IN ('open', 'in_progress', 'closed')),
    requested_on DATE NOT NULL
);

-- Sample data. IDs are explicit so the examples are easy to follow.
INSERT INTO hostels (hostel_id, name, address) VALUES
    (1, 'Maple House', '12 North Road'),
    (2, 'Cedar Hall', '8 College Avenue'),
    (3, 'Pine Lodge', '4 West Street')
ON CONFLICT DO NOTHING;

INSERT INTO rooms (room_id, hostel_id, room_number, room_type, capacity, monthly_fee) VALUES
    (101, 1, '101', 'double', 2, 450.00),
    (102, 1, '102', 'single', 1, 600.00),
    (201, 2, '201', 'dormitory', 4, 300.00),
    (202, 2, '202', 'double', 2, 425.00)
ON CONFLICT DO NOTHING;

INSERT INTO students (student_id, first_name, last_name, email, phone, admission_date) VALUES
    (1, 'Asha', 'Rao', 'asha.rao@example.edu', '555-0101', '2026-08-15'),
    (2, 'Ben', 'Lee', 'ben.lee@example.edu', '555-0102', '2026-08-16'),
    (3, 'Cara', 'Singh', 'cara.singh@example.edu', '555-0103', '2026-08-17'),
    (4, 'Dev', 'Patel', 'dev.patel@example.edu', '555-0104', '2026-08-18'),
    (5, 'Eli', 'Chen', 'eli.chen@example.edu', '555-0105', '2026-08-19')
ON CONFLICT DO NOTHING;

INSERT INTO allocations (allocation_id, student_id, room_id, start_date, end_date, status) VALUES
    (1001, 1, 101, '2026-08-15', NULL, 'active'),
    (1002, 2, 101, '2026-08-16', NULL, 'active'),
    (1003, 3, 201, '2026-08-17', NULL, 'active'),
    (1004, 4, 202, '2026-08-18', '2026-11-30', 'ended')
ON CONFLICT DO NOTHING;

INSERT INTO payments (payment_id, allocation_id, amount, paid_on, status) VALUES
    (2001, 1001, 450.00, '2026-09-01', 'paid'),
    (2002, 1001, 450.00, '2026-10-01', 'paid'),
    (2003, 1002, 450.00, '2026-09-01', 'pending'),
    (2004, 1003, 300.00, '2026-09-01', 'paid'),
    (2005, 1004, 425.00, '2026-09-01', 'paid')
ON CONFLICT DO NOTHING;

INSERT INTO maintenance_requests (request_id, room_id, description, status, requested_on) VALUES
    (3001, 102, 'Desk lamp needs replacement', 'open', '2026-09-03'),
    (3002, 201, 'Bathroom tap is leaking', 'in_progress', '2026-09-04'),
    (3003, 202, 'Window latch repaired', 'closed', '2026-09-05')
ON CONFLICT DO NOTHING;

-- CRUD and filtering examples.
SELECT student_id, first_name, last_name, email
FROM students
WHERE student_id IN (1, 3, 5);

SELECT payment_id, amount, paid_on
FROM payments
WHERE paid_on BETWEEN '2026-09-01' AND '2026-09-30';

SELECT student_id, first_name, last_name, email
FROM students
WHERE email LIKE '%example.edu';

INSERT INTO students (student_id, first_name, last_name, email, phone, admission_date)
VALUES (999, 'Test', 'Resident', 'test.resident@example.edu', '555-0199', CURRENT_DATE)
ON CONFLICT (student_id) DO NOTHING;

UPDATE students
SET phone = '555-0198'
WHERE student_id = 999;

SELECT student_id, first_name, last_name, phone
FROM students
WHERE student_id = 999;

DELETE FROM students
WHERE student_id = 999;

-- INNER JOIN: only students with an allocation.
SELECT s.student_id, s.first_name, s.last_name, h.name AS hostel, r.room_number
FROM students AS s
INNER JOIN allocations AS a ON a.student_id = s.student_id
INNER JOIN rooms AS r ON r.room_id = a.room_id
INNER JOIN hostels AS h ON h.hostel_id = r.hostel_id
WHERE a.status = 'active'
ORDER BY h.name, r.room_number, s.student_id;

-- LEFT JOIN: include rooms with no active allocation.
SELECT h.name AS hostel, r.room_number, COUNT(a.allocation_id) AS active_residents
FROM hostels AS h
JOIN rooms AS r ON r.hostel_id = h.hostel_id
LEFT JOIN allocations AS a ON a.room_id = r.room_id AND a.status = 'active'
GROUP BY h.hostel_id, h.name, r.room_id, r.room_number
ORDER BY h.name, r.room_number;

-- RIGHT JOIN: preserve hostels that have no rooms (Pine Lodge).
SELECT h.name AS hostel, r.room_number
FROM rooms AS r
RIGHT JOIN hostels AS h ON h.hostel_id = r.hostel_id
ORDER BY h.name, r.room_number;

-- FULL OUTER JOIN: show all rooms, including those with no maintenance request.
SELECT r.room_number, m.description, m.status AS request_status
FROM rooms AS r
FULL OUTER JOIN maintenance_requests AS m ON m.room_id = r.room_id
ORDER BY r.room_number, m.request_id;

-- GROUP BY and HAVING: paid revenue per hostel, keeping totals above $400.
SELECT h.name AS hostel,
       COUNT(DISTINCT a.student_id) FILTER (WHERE a.status = 'active') AS active_residents,
       SUM(p.amount) FILTER (WHERE p.status = 'paid') AS paid_revenue,
       AVG(p.amount) FILTER (WHERE p.status = 'paid') AS average_payment
FROM hostels AS h
JOIN rooms AS r ON r.hostel_id = h.hostel_id
JOIN allocations AS a ON a.room_id = r.room_id
LEFT JOIN payments AS p ON p.allocation_id = a.allocation_id
GROUP BY h.hostel_id, h.name
HAVING SUM(p.amount) FILTER (WHERE p.status = 'paid') > 400
ORDER BY paid_revenue DESC;

-- View: every room, including vacant rooms, with its active resident count.
CREATE VIEW IF NOT EXISTS room_occupancy AS
SELECT h.name AS hostel, r.room_id, r.room_number, r.capacity,
       COUNT(a.allocation_id) FILTER (WHERE a.status = 'active') AS active_residents
FROM hostels AS h
JOIN rooms AS r ON r.hostel_id = h.hostel_id
LEFT JOIN allocations AS a ON a.room_id = r.room_id
GROUP BY h.hostel_id, h.name, r.room_id, r.room_number, r.capacity;

SELECT * FROM room_occupancy ORDER BY hostel, room_number;

-- SQLite indexes use B-tree storage. Unique constraints create indexes too;
-- this composite index and partial index support common lookups.
CREATE INDEX IF NOT EXISTS idx_allocations_room_status
    ON allocations (room_id, status);
CREATE INDEX IF NOT EXISTS idx_payments_allocation
    ON payments (allocation_id);
CREATE INDEX IF NOT EXISTS idx_open_maintenance_room
    ON maintenance_requests (room_id)
    WHERE status <> 'closed';

-- ROLLBACK discards the test change and leaves the payment paid.
BEGIN;
UPDATE payments SET status = 'refunded' WHERE payment_id = 2001;
ROLLBACK;
SELECT payment_id, status FROM payments WHERE payment_id = 2001;

-- COMMIT persists the inserted record; the following DELETE cleans it up.
BEGIN;
INSERT INTO students (student_id, first_name, last_name, email, phone, admission_date)
VALUES (998, 'Transaction', 'Demo', 'transaction.demo@example.edu', NULL, CURRENT_DATE)
ON CONFLICT (student_id) DO NOTHING;
COMMIT;
SELECT student_id, email FROM students WHERE student_id = 998;
DELETE FROM students WHERE student_id = 998;

-- SQLite provides serializable isolation by default. READ UNCOMMITTED is
-- available only between connections using shared cache.
PRAGMA read_uncommitted;
BEGIN;
SELECT COUNT(*) AS student_count FROM students;
ROLLBACK;

-- Normalization notes:
-- 1NF: columns hold single values; there are no repeating room/student columns.
-- 2NF: non-key attributes in these tables depend on the whole primary key.
-- 3NF: student, room, hostel, allocation, and payment facts live in separate
-- tables; non-key facts are not copied through transitive relationships.
