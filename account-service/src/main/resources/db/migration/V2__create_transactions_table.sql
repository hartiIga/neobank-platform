CREATE TABLE t_transactions (
    id VARCHAR(36) PRIMARY KEY,
    account_id VARCHAR(36) NOT NULL REFERENCES t_accounts(id),-- FK links every transaction to its account
    type VARCHAR(20) NOT NULL,   -- DEPOSIT or WITHDRAWAL
    amount NUMERIC(19, 4) NOT NULL CHECK (amount > 0), -- Amount must always be strictly positive at the DB level too
    balance_after NUMERIC(19, 4) NOT NULL CHECK (balance_after >= 0),  -- Audit snapshot of the account balance right after this transaction
    idempotency_key VARCHAR(64) NOT NULL UNIQUE,
    created_at timestamptz NOT NULL
);

-- Index speeds up "GET /api/v1/accounts/{id}/transactions" (avoiding full table scans!)
CREATE INDEX idx_transactions_account_id ON t_transactions(account_id);