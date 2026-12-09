-- Day 21: COMMIT, ROLLBACK, ACID properties, and isolation awareness.
PRAGMA foreign_keys = ON;
PRAGMA read_uncommitted = 0;

CREATE TABLE accounts (
    account_id INTEGER PRIMARY KEY,
    account_name TEXT NOT NULL,
    balance INTEGER NOT NULL CHECK (balance >= 0)
);

CREATE TABLE transfer_log (
    transfer_id INTEGER PRIMARY KEY,
    from_account_id INTEGER NOT NULL,
    to_account_id INTEGER NOT NULL,
    amount INTEGER NOT NULL CHECK (amount > 0),
    FOREIGN KEY (from_account_id) REFERENCES accounts (account_id),
    FOREIGN KEY (to_account_id) REFERENCES accounts (account_id)
);

INSERT INTO accounts (account_id, account_name, balance) VALUES
    (1, 'Asha', 5000),
    (2, 'Ravi', 3000);

-- COMMIT example: the debit, credit, and audit row become permanent together.
BEGIN;

UPDATE accounts
SET balance = balance - 800
WHERE account_id = 1;

UPDATE accounts
SET balance = balance + 800
WHERE account_id = 2;

INSERT INTO transfer_log
    (transfer_id, from_account_id, to_account_id, amount)
VALUES
    (101, 1, 2, 800);

COMMIT;

SELECT account_id, account_name, balance
FROM accounts
ORDER BY account_id;

-- ROLLBACK example: a balance check prevents the debit, and rollback
-- cancels the remaining transaction work.
BEGIN;

UPDATE accounts
SET balance = balance - 9000
WHERE account_id = 2 AND balance >= 9000;

ROLLBACK;

-- Both account balances and the transfer log remain unchanged.
SELECT account_id, account_name, balance
FROM accounts
ORDER BY account_id;

SELECT transfer_id, from_account_id, to_account_id, amount
FROM transfer_log
ORDER BY transfer_id;

-- SAVEPOINT example: keep the first 200 change and cancel only the 50 change.
BEGIN;

UPDATE accounts
SET balance = balance - 200
WHERE account_id = 1;

SAVEPOINT partial_change;

UPDATE accounts
SET balance = balance + 50
WHERE account_id = 1;

ROLLBACK TO partial_change;
RELEASE partial_change;

COMMIT;

-- Final expected balances: Asha 4000 and Ravi 3800.
SELECT account_id, account_name, balance
FROM accounts
ORDER BY account_id;
                -- Isolation is engine-specific. This connection explicitly disables
-- SQLite read-uncommitted behavior, reducing the risk of dirty reads.
PRAGMA read_uncommitted;
