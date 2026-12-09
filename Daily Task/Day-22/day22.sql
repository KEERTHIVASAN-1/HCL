-- Day 22: AI-assisted SQL generation and validation of joins and aggregations.
PRAGMA foreign_keys = ON;

CREATE TABLE students (
    student_id INTEGER PRIMARY KEY,
    student_name TEXT NOT NULL
);

CREATE TABLE courses (
    course_id INTEGER PRIMARY KEY,
    course_name TEXT NOT NULL,
    fee INTEGER NOT NULL CHECK (fee >= 0)
);

CREATE TABLE enrollments (
    enrollment_id INTEGER PRIMARY KEY,
    student_id INTEGER NOT NULL,
    course_id INTEGER NOT NULL,
    enrollment_status TEXT NOT NULL
        CHECK (enrollment_status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),
    FOREIGN KEY (student_id) REFERENCES students (student_id),
    FOREIGN KEY (course_id) REFERENCES courses (course_id),
    UNIQUE (student_id, course_id)
);

INSERT INTO students (student_id, student_name) VALUES
    (1, 'Asha'),
    (2, 'Ravi'),
    (3, 'Meena');

INSERT INTO courses (course_id, course_name, fee) VALUES
    (101, 'SQL', 5000),
    (102, 'Java', 7000),
    (103, 'Cloud', 6000);

INSERT INTO enrollments
    (enrollment_id, student_id, course_id, enrollment_status)
VALUES
    (1001, 1, 101, 'ACTIVE'),
    (1002, 1, 102, 'COMPLETED'),
    (1003, 2, 101, 'ACTIVE'),
    (1004, 3, 103, 'CANCELLED');

-- Copilot-style join: list active/completed courses for each student.
-- Validation: every result must join to an existing student and course.
SELECT s.student_id,
       s.student_name,
       c.course_name,
       e.enrollment_status
FROM students AS s
JOIN enrollments AS e
  ON e.student_id = s.student_id
JOIN courses AS c
  ON c.course_id = e.course_id
WHERE e.enrollment_status <> 'CANCELLED'
ORDER BY s.student_id, c.course_name;

-- Wrong AI-style aggregation:
-- It counts enrollment rows but could also count one student as enrolled
-- because the wrong join key or missing status filter would inflate results.
SELECT s.student_name,
       COUNT(*) AS mistaken_enrollment_count
FROM students AS s
JOIN enrollments AS e
  ON e.student_id = s.student_id
GROUP BY s.student_id, s.student_name;

-- Correct validation: count only active and completed enrollments.
SELECT s.student_name,
       COUNT(e.enrollment_id) AS active_or_completed_count
FROM students AS s
LEFT JOIN enrollments AS e
  ON e.student_id = s.student_id
 AND e.enrollment_status IN ('ACTIVE', 'COMPLETED')
GROUP BY s.student_id, s.student_name
ORDER BY s.student_name;

-- AI-generated aggregation: total fees for valid enrollments.
-- SUM belongs on courses.fee, but JOIN and status filtering must be correct.
SELECT s.student_name,
       SUM(c.fee) AS total_active_completed_fees
FROM students AS s
JOIN enrollments AS e
  ON e.student_id = s.student_id
 AND e.enrollment_status IN ('ACTIVE', 'COMPLETED')
JOIN courses AS c
  ON c.course_id = e.course_id
GROUP BY s.student_id, s.student_name
HAVING SUM(c.fee) >= 5000
ORDER BY total_active_completed_fees DESC;

-- Independent validation for Asha:
-- The expected fee is SQL (5000) + Java (7000) = 12000.
SELECT SUM(fee) AS asha_fee_validation
FROM courses
WHERE course_name IN ('SQL', 'Java');

-- Validation using enrollment counts and unique course references.
SELECT s.student_name,
       COUNT(DISTINCT e.course_id) AS unique_course_count,
       COUNT(e.enrollment_id) AS enrollment_row_count
FROM students AS s
LEFT JOIN enrollments AS e
  ON e.student_id = s.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(DISTINCT e.course_id) <> COUNT(e.enrollment_id)
    OR COUNT(DISTINCT e.course_id) > 2;

-- A LEFT JOIN must preserve Meena, even though she has no non-cancelled course.
SELECT s.student_name,
       COUNT(c.course_id) AS valid_course_count
FROM students AS s
LEFT JOIN enrollments AS e
  ON e.student_id = s.student_id
 AND e.enrollment_status IN ('ACTIVE', 'COMPLETED')
LEFT JOIN courses AS c
  ON c.course_id = e.course_id
GROUP BY s.student_id, s.student_name
ORDER BY s.student_name;
