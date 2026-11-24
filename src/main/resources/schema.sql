CREATE TABLE accounts (
    account_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id INTEGER NOT NULL REFERENCES customers(customer_id),

    account_number VARCHAR(17) NOT NULL UNIQUE CHECK (account_number ~ '^[0-9]{1,17}$'),

    account_type VARCHAR(8) NOT NULL CHECK (account_type IN ('CHECKING', 'SAVINGS')),

    balance NUMERIC(11,2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),

    status VARCHAR(6) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE transactions (
    transaction_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    account_id INTEGER NOT NULL REFERENCES accounts(account_id),
    other_account_id INTEGER REFERENCES accounts(account_id),

    initiated_employee_id INTEGER REFERENCES employees(employee_id),
    transaction_type VARCHAR(12) NOT NULL
        CHECK (
            (
                transaction_type IN ('DEPOSIT', 'WITHDRAWAL')
                AND other_account_id IS NULL
            )
            OR
            (
                transaction_type IN ('TRANSFER_IN', 'TRANSFER_OUT')
                AND other_account_id IS NOT NULL
                AND other_account_id <> account_id
                AND initiated_employee_id IS NULL
                AND transfer_id IS NOT NULL
            )
            OR
            (
                transaction_type IN ('WIRE_IN', 'WIRE_OUT')
                AND initiated_employee_id IS NOT NULL
                AND other_account_id IS NOT NULL
                AND other_account_id <> account_id
                AND transfer_id IS NOT NULL
            )
        ),

    amount NUMERIC(11,2) NOT NULL CHECK (amount > 0),

    result_balance NUMERIC(11,2) NOT NULL CHECK (result_balance >= 0),

    transfer_id INTEGER,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
