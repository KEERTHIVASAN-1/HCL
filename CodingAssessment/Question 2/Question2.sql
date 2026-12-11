-- Question 2: Online Course Enrollment and Analytics Management System
-- SQLite, like the single-file SQL exercises in Daily Task/Day-22.
PRAGMA foreign_keys = ON;

-- Table design: primary/foreign keys, unique email, and data validation checks.
CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE NOT NULL
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10, 2) NOT NULL CHECK (course_fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('Enrolled', 'Completed', 'Cancelled')),
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (course_id) REFERENCES Course(course_id)
);

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL CHECK (amount >= 0),
    payment_date DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL CHECK (payment_status IN ('Paid', 'Pending', 'Failed')),
    FOREIGN KEY (enrollment_id) REFERENCES Enrollment(enrollment_id)
);

-- Data insertion: 10 students, 5 courses, 15 enrollments, and 15 payments.
INSERT INTO Student VALUES
(1, 'Asha Patel', 'Computer Science', 'asha@example.com', '2024-06-01'),
(2, 'Ben Smith', 'Mathematics', 'ben@example.com', '2024-06-02'),
(3, 'Chen Lee', 'Computer Science', 'chen@example.com', '2024-06-03'),
(4, 'Diya Kumar', 'Physics', 'diya@example.com', '2024-06-04'),
(5, 'Ethan Jones', 'Mathematics', 'ethan@example.com', '2024-06-05'),
(6, 'Fatima Ali', 'Computer Science', 'fatima@example.com', '2024-06-06'),
(7, 'Gabe Brown', 'Physics', 'gabe@example.com', '2024-06-07'),
(8, 'Hana Chen', 'Mathematics', 'hana@example.com', '2024-06-08'),
(9, 'Ivan Garcia', 'Physics', 'ivan@example.com', '2024-06-09'),
(10, 'Jia Wilson', 'Computer Science', 'jia@example.com', '2024-06-10');

INSERT INTO Course VALUES
(101, 'Java Programming', 'Programming', 15000.00),
(102, 'SQL Fundamentals', 'Database', 8000.00),
(103, 'Python Basics', 'Programming', 18000.00),
(104, 'Data Analytics', 'Analytics', 20000.00),
(105, 'Web Development', 'Programming', 4500.00);

INSERT INTO Enrollment VALUES
(2001, 1, 101, '2024-07-01', 'Enrolled'),
(2002, 1, 102, '2024-07-02', 'Enrolled'),
(2003, 2, 101, '2024-07-03', 'Enrolled'),
(2004, 2, 103, '2024-07-04', 'Enrolled'),
(2005, 3, 101, '2024-07-05', 'Enrolled'),
(2006, 3, 104, '2024-07-06', 'Enrolled'),
(2007, 4, 101, '2024-07-07', 'Enrolled'),
(2008, 4, 105, '2024-07-08', 'Enrolled'),
(2009, 5, 102, '2024-07-09', 'Enrolled'),
(2010, 5, 103, '2024-07-10', 'Enrolled'),
(2011, 6, 102, '2024-07-11', 'Enrolled'),
(2012, 6, 104, '2024-07-12', 'Enrolled'),
(2013, 7, 102, '2024-07-13', 'Enrolled'),
(2014, 8, 103, '2024-07-14', 'Enrolled'),
(2015, 9, 103, '2024-07-15', 'Enrolled');

INSERT INTO Payment VALUES
(5001, 2001, 15000.00, '2024-07-01', 'Paid'),
(5002, 2002, 8000.00, '2024-07-02', 'Paid'),
(5003, 2003, 5000.00, '2024-07-03', 'Pending'),
(5004, 2004, 18000.00, '2024-07-04', 'Paid'),
(5005, 2005, 15000.00, '2024-07-05', 'Paid'),
(5006, 2006, 0.00, '2024-07-06', 'Failed'),
(5007, 2007, 6000.00, '2024-07-07', 'Pending'),
(5008, 2008, 4500.00, '2024-07-08', 'Paid'),
(5009, 2009, 8000.00, '2024-07-09', 'Paid'),
(5010, 2010, 18000.00, '2024-07-10', 'Paid'),
(5011, 2011, 3000.00, '2024-07-11', 'Pending'),
(5012, 2012, 20000.00, '2024-07-12', 'Paid'),
(5013, 2013, 0.00, '2024-07-13', 'Failed'),
(5014, 2014, 18000.00, '2024-07-14', 'Paid'),
(5015, 2015, 18000.00, '2024-07-15', 'Paid');

-- 1. Students in a particular department.
-- Query output: these SELECTs display student lists, reports, and payment results.
SELECT *
FROM Student
WHERE department = 'Computer Science';

-- 2. Courses with fees from Rs. 5,000 to Rs. 20,000, inclusive.
SELECT *
FROM Course
WHERE course_fee BETWEEN 5000 AND 20000;

-- 3. Students enrolled in more than one course.
SELECT s.student_id, s.student_name, COUNT(DISTINCT e.course_id) AS course_count
FROM Student s
INNER JOIN Enrollment e ON e.student_id = s.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(DISTINCT e.course_id) > 1;

-- Correlated subquery: another way to find students taking multiple courses.
SELECT s.student_id, s.student_name
FROM Student s
WHERE (SELECT COUNT(*)
       FROM Enrollment e
       WHERE e.student_id = s.student_id) > 1;

-- 4. All students, including students with no enrollments.
SELECT s.student_id, s.student_name, e.enrollment_id, c.course_name
FROM Student s
LEFT JOIN Enrollment e ON e.student_id = s.student_id
LEFT JOIN Course c ON c.course_id = e.course_id;

-- 5. Course-wise enrollment report.
-- Aggregation: GROUP BY and COUNT report each course's enrollments.
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS enrollment_count
FROM Course c
LEFT JOIN Enrollment e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name;

-- 6. Courses with more than three enrollments.
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS enrollment_count
FROM Course c
INNER JOIN Enrollment e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;

-- 7. Total revenue from successful payments.
SELECT SUM(amount) AS total_revenue
FROM Payment
WHERE payment_status = 'Paid';

-- 8. Student, course, enrollment date, and payment status.
-- View combines enrollment, student, course, and payment details.
CREATE VIEW StudentCoursePaymentView AS
SELECT s.student_name, c.course_name, e.enrollment_date, p.payment_status
FROM Enrollment e
INNER JOIN Student s ON s.student_id = e.student_id
INNER JOIN Course c ON c.course_id = e.course_id
LEFT JOIN Payment p ON p.enrollment_id = e.enrollment_id;

SELECT * FROM StudentCoursePaymentView;

-- 9. Index for looking up enrollments by student.
CREATE INDEX idx_enrollment_student_id ON Enrollment(student_id);

-- 10. Students who have not completed payment (including missing payments).
SELECT DISTINCT s.student_id, s.student_name, e.enrollment_id, p.payment_status
FROM Student s
INNER JOIN Enrollment e ON e.student_id = s.student_id
LEFT JOIN Payment p ON p.enrollment_id = e.enrollment_id
WHERE p.payment_id IS NULL OR p.payment_status <> 'Paid';

-- 11. Transaction examples.
-- CRUD: INSERT adds records; SELECT reads them; UPDATE and DELETE are shown below.
-- ACID awareness: COMMIT makes the fee update permanent; ROLLBACK cancels the DELETE.
BEGIN TRANSACTION;
UPDATE Course SET course_fee = course_fee + 500 WHERE course_id = 101;
COMMIT;

BEGIN TRANSACTION;
DELETE FROM Payment WHERE payment_id = 5013;
ROLLBACK;

SELECT course_id, course_name, course_fee
FROM Course
WHERE course_id IN (101, 102);

SELECT payment_id, payment_status
FROM Payment
WHERE payment_id = 5013;
