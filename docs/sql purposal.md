## General Notes
* Original i wanted one table for user, customer employee, it would make some things easier and avoid some joins but the separation felt wrong.

* What i don't like:
  * phone, address, first_name, last_name, created_at, and status are all repeated in both employee and customer.
    * This could be fixed by making a person table and having them both inherit from a person table. At that point it would just be back to one table for user, customer and employee. The same logic that lead me to that to begin with.    


## Relations:
* One customer || one employee TO one user --- user must be made before customer or employee
* One customer TO many accounts
* One account TO many transactions

## Tables
  
### Users NOT NEEDED
```PostgreSQL
CREATE TABLE users (
    user_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    
    role VARCHAR(4) NOT NULL CHECK (role IN ('CUST', 'EMP')), -- CUST-Customer EMP-Employee
    
    status VARCHAR(8) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'DISABLED', 'FROZEN')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```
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

    account_number VARCHAR(17) NOT NULL UNIQUE,

    account_type VARCHAR(8) NOT NULL CHECK (account_type IN ('CHECKING', 'SAVINGS')),

    balance NUMERIC(11,2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),

    status VARCHAR(6) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```
### Transactions
Things get odd here. The options were to have a extra columns to have destination and source, amounts account and routing number. Or have one column for each and a transaction_type that determines how each account, amount and routing number is used.
* this transaction must create an opposite transaction if using a transfer in or out to the internal account number.

```PostgreSQL
CREATE TABLE transactions (
    transaction_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    account_id INTEGER NOT NULL REFERENCES accounts(account_id),
    other_account_id INTEGER REFERENCES accounts(account_id),

    initiated_employee_id BIGINT REFERENCES employees(employee_id)
           CHECK ( transaction_type NOT IN ('WIRE_IN', 'WIRE_OUT') OR initiated_employee_id IS NOT NULL ),

    transaction_type VARCHAR(12) NOT NULL
        CHECK (
        (
             transaction_type IN ('DEPOSIT', 'WITHDRAWAL')
             AND other_account_id IS NULL
        )
        OR
        (
             transaction_type IN (
                 'TRANSFER_IN', 'TRANSFER_OUT', 'WIRE_IN', 'WIRE_OUT'
        )
             AND other_account_id IS NOT NULL
            AND other_account_id <> account_id
        )
        ),

    amount NUMERIC(11,2) NOT NULL CHECK (amount > 0),

    result_balance NUMERIC(11,2) NOT NULL CHECK (amount >= 0),

    transfer_id INTEGER,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```
