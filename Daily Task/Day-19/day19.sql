-- Day 19: Relational database concepts and CRUD using a small hostel database.
PRAGMA foreign_keys = ON;

-- CREATE: define two related tables.
CREATE TABLE rooms (
    room_id INTEGER PRIMARY KEY,
    room_number TEXT NOT NULL UNIQUE,
    floor INTEGER NOT NULL,
    monthly_fee INTEGER NOT NULL CHECK (monthly_fee >= 0)
);

CREATE TABLE students (
    student_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    room_id INTEGER NOT NULL,
    FOREIGN KEY (room_id) REFERENCES rooms (room_id)
);

-- INSERT: add rooms before students because students refer to rooms.
INSERT INTO rooms (room_id, room_number, floor, monthly_fee) VALUES
    (1, 'A-101', 1, 10000),
    (2, 'B-201', 2, 12000),
    (3, 'C-301', 3, 15000);

INSERT INTO students (student_id, name, email, room_id) VALUES
    ('S01', 'Asha', 'asha@example.com', 1),
    ('S02', 'Ravi', 'ravi@example.com', 2),
    ('S03', 'Meena', 'meena@example.com', 3),
    ('S04', 'Arun', 'arun@example.com', 2);

-- SELECT with WHERE: find students in room 2.
SELECT student_id, name
FROM students
WHERE room_id = 2;

-- SELECT with IN: find rooms on floor 1 or floor 3.
SELECT room_number, floor
FROM rooms
WHERE floor IN (1, 3);

-- SELECT with BETWEEN: find rooms with fees from 10000 through 12000.
SELECT room_number, monthly_fee
FROM rooms
WHERE monthly_fee BETWEEN 10000 AND 12000;

-- SELECT with LIKE: find students whose names start with A.
SELECT student_id, name
FROM students
WHERE name LIKE 'A%';

-- JOIN: show each student together with their room number.
SELECT students.name, rooms.room_number
FROM students
JOIN rooms ON students.room_id = rooms.room_id;

-- UPDATE: move Meena to room 2.
UPDATE students
SET room_id = 2
WHERE student_id = 'S03';

-- DELETE: remove Arun's student record.
DELETE FROM students
WHERE student_id = 'S04';

-- Check the final student list.
SELECT student_id, name, room_id
FROM students
ORDER BY student_id;
