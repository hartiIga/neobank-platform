create table t_accounts (
    id VARCHAR(36) PRIMARY KEY,-- UUIDv7 string is 36 chars (xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx)
    account_number varchar(34) NOT NULL UNIQUE,-- Unique IBAN/NeoBank account number across the entire bank
    owner_name varchar(100) NOT NULL,
    balance NUMERIC(19, 4) NOT NULL CHECK (balance >= 0),  -- Exact banking decimal; CHECK constraint guarantees balance can NEVER go negative in the DB
    currency varchar(3) NOT NULL,
    status varchar(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL  -- Always stored in UTC with timezone awareness
)