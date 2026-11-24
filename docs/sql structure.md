## Notes or changes   

## Relations:
* One customer || one employee TO one user --- user must be made before customer or employee
* One customer TO many accounts
* One account TO many transactions

## Tables

### Customers
```PostgreSQL
CREATE TABLE customers (
    customer_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,

    phone VARCHAR(10) NOT NULL,

    street_address VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    state VARCHAR(2) NOT NULL,
    zip_code VARCHAR(5) NOT NULL,

    status VARCHAR(8) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'CLOSED')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
    );
```
### Employees
```PostgreSQL
CREATE TABLE employees (
    employee_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,

    phone VARCHAR(10) NOT NULL,

    street_address VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    state VARCHAR(2) NOT NULL,
    zip_code VARCHAR(5) NOT NULL,

    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'TERMINATED')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP

    -- Could add role but not seeing that it would be used. 
);
```
### Accounts
```PostgreSQL
CREATE TABLE accounts (
    account_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id INTEGER NOT NULL REFERENCES customers(customer_id),

    account_number VARCHAR(17) NOT NULL UNIQUE CHECK (account_number ~ '^[0-9]{1,17}$'),

    account_type VARCHAR(8) NOT NULL CHECK (account_type IN ('CHECKING', 'SAVINGS')),

    balance NUMERIC(11,2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),

    status VARCHAR(6) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```
### Transactions
* tranaction_id - the pk on Transaction table
* account_id - customers account
* other_account_id - if a second account is involved
* initiated_employee_id - employee that performed Transaction
* transaction_type
  * deposit, withdrawal - no other account
  * transfer in/out - customer use, between their own or other users accounts (us14)
  * wire in/out - employee use, between their own or other users accounts (us14)
* amount - amount of transaction
* result_balance - accounts resulting balance 
* transfer_id - the transaction id of the matching transaction
* created_at - timestamp of transaction

```PostgreSQL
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
```
