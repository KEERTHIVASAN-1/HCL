-- Day 20: Joins, aggregations, views, indexes, and constraints.
PRAGMA foreign_keys = ON;

CREATE TABLE customers (
    customer_id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE
);

CREATE TABLE orders (
    order_id INTEGER PRIMARY KEY,
    customer_id INTEGER NOT NULL,
    amount REAL NOT NULL CHECK (amount >= 0),
    FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
        ON DELETE CASCADE
);

INSERT INTO customers (customer_id, name, email) VALUES
    (1, 'Asha', 'asha@example.com'),
    (2, 'Ravi', 'ravi@example.com'),
    (3, 'Meena', 'meena@example.com');

INSERT INTO orders (order_id, customer_id, amount) VALUES
    (101, 1, 120.00),
    (102, 1, 80.00),
    (103, 2, 250.00);

-- INNER JOIN: only customers with orders.
SELECT c.name, o.order_id, o.amount
FROM customers AS c
INNER JOIN orders AS o ON o.customer_id = c.customer_id;

-- LEFT JOIN: include customers without orders.
SELECT c.name, o.order_id
FROM customers AS c
LEFT JOIN orders AS o ON o.customer_id = c.customer_id;

-- RIGHT JOIN: include every customer (SQLite 3.39+).
SELECT c.name, o.order_id
FROM orders AS o
RIGHT JOIN customers AS c ON o.customer_id = c.customer_id;

-- FULL JOIN: include unmatched rows from either side (SQLite 3.39+).
SELECT c.name, o.order_id
FROM customers AS c
FULL JOIN orders AS o ON o.customer_id = c.customer_id;

-- Aggregate each customer's orders; HAVING filters the groups.
SELECT c.name,
       COUNT(o.order_id) AS order_count,
       COALESCE(SUM(o.amount), 0) AS total_spent,
       AVG(o.amount) AS average_order
FROM customers AS c
LEFT JOIN orders AS o ON o.customer_id = c.customer_id
GROUP BY c.customer_id, c.name
HAVING COALESCE(SUM(o.amount), 0) >= 100;

-- A view saves a query for reuse.
CREATE VIEW customer_order_totals AS
SELECT c.customer_id, c.name, COUNT(o.order_id) AS order_count,
       COALESCE(SUM(o.amount), 0) AS total_spent
FROM customers AS c
LEFT JOIN orders AS o ON o.customer_id = c.customer_id
GROUP BY c.customer_id, c.name;

SELECT * FROM customer_order_totals;

-- Index the foreign key to speed up customer/order lookups.
CREATE INDEX idx_orders_customer_id ON orders (customer_id);

-- Deleting a customer also deletes their orders (ON DELETE CASCADE).
-- DELETE FROM customers WHERE customer_id = 2;
