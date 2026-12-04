# File Structure

Files with similar responsibilities are grouped on the same line. Folder paths are combined where there is only one level of nesting.

- **docs/** — Project documentation
	- .Requirements.md, file structure.md, sql structure.md
- **src/main/java/com/banking/** — Application source code
	- Main.java — Application entry point
	- **config/** — Database connections and configuration
		- MongoConnection.java, PostgresConnection.java
	- **dao/** — Interfaces defining database operations
		- AccountDao.java, CustomerDao.java, EmployeeDao.java, TransactionDao.java
		- AccountNoteDao.java, ActivityLogDao.java
		- **sql/** — PostgreSQL DAO implementations
			- AccountDaoImpl.java, CustomerDaoImpl.java, EmployeeDaoImpl.java, TransactionDaoImpl.java
		- **mongo/** — MongoDB DAO implementations
			- AccountNoteDaoImpl.java, ActivityLogDaoImpl.java
		- **util/** — Shared JDBC operations
			- JdbcUtil.java
	- **enums/** — Defined values for statuses and employee actions
		- CustomerStatus.java, EmployeeStatus.java, ActivityActionType.java
	- **exception/** — Custom application exceptions
		- DatabaseException.java, UnauthorizedException.java, ValidationException.java
	- **menu/** — Console menus and navigation
		- MainMenu.java, RegisterMenu.java, CustomerMenu.java
		- EmployeeMenu.java, EmployeeAccountMenu.java, EmployeeCustomers.java
		- **util/** — Reusable console operations
			- Auth.java, MenuUtil.java — Authentication and menu utilities
			- **accounts/** — Account selection, management and display
				- AccountSelector.java, AccountStatus.java, CloseAccount.java, OpenAccount.java, PrintAccounts.java, ViewAccounts.java
			- **io/** — Console input and output
				- UserInput.java, UserOutput.java
			- **logs/** — Activity log display and filtering
				- ActivityLogs.java
			- **notes/** — Account note creation, display and searching
				- AccountNotes.java
			- **transactions/** — Banking transaction prompts and history
				- DepositOrWithdraw.java, Transfer.java, WireTransfer.java, PrintTransactions.java, TransactionHistory.java
			- **user/** — Customer profile management
				- CustomerProfile.java
	- **model/** — Application data and operation results
		- Account.java, Customer.java, Employee.java, Transaction.java
		- AccountNote.java, ActivityLog.java, OperationResult.java
	- **service/** — Business logic, validation and banking workflows
		- AccountService.java, CustomerService.java, EmployeeService.java — Account and user management
		- TransactionService.java, EmployeeTransferService.java — Money movement
		- AccountNoteService.java, ActivityLogService.java — Notes and activity logging
		- **util/** — Shared password and validation utilities
			- PasswordUtil.java, ValidationUtil.java
- **src/main/resources/** — Database schema scripts
	- schema.sql, schema.mongo
- **src/test/java/com/banking/service/** — Service layer unit tests
	- AccountServiceTest.java, CustomerServiceTest.java, EmployeeServiceTest.java
	- TransactionServiceTest.java, EmployeeTransferServiceTest.java
	- AccountNoteServiceTest.java, ActivityLogServiceTest.java
- pom.xml — Maven dependencies and build configuration
- README.md — Project overview and setup instructions

<br>

# PostgreSQL Structure

All fields are required unless marked nullable. PK = primary key; FK = foreign key.
Tables
- customers — Customer information and credentials
  - customer_id — INTEGER, PK, identity
  - first_name, last_name — VARCHAR(50)
  - username — VARCHAR(50), unique
  - password_hash — VARCHAR(255)
  - phone — VARCHAR(10)
  - street_address — VARCHAR(100)
  - city — VARCHAR(50)
  - state — VARCHAR(2)
  - zip_code — VARCHAR(5)
  - status — VARCHAR(8), ACTIVE or CLOSED; defaults to ACTIVE
  - created_at — TIMESTAMPTZ, defaults to current timestamp
- employees — Employee information and credentials
  - employee_id — INTEGER, PK, identity
  - Same name, credential, contact, address and timestamp fields as customers
  - status — VARCHAR(10), ACTIVE or TERMINATED; defaults to ACTIVE
- accounts — Customer bank accounts
  - account_id — INTEGER, PK, identity
  - customer_id — INTEGER, FK to customers
  - account_number — VARCHAR(17), unique, 1 to 17 digits; defaults to a random 12 digit number
  - account_type — VARCHAR(8), CHECKING or SAVINGS
  - balance — NUMERIC(11,2), nonnegative, defaults to 0.00
  - status — VARCHAR(6), ACTIVE, FROZEN or CLOSED; defaults to ACTIVE
  - created_at — TIMESTAMPTZ, defaults to current timestamp
- transactions — Records of money movement
  - transaction_id — INTEGER, PK, identity
  - account_id — INTEGER, FK to accounts
  - other_account_id — INTEGER, FK to accounts, nullable
  - initiated_employee_id — INTEGER, FK to employees, nullable
  - transaction_type — VARCHAR(12), see transaction rules below
  - amount — NUMERIC(11,2), greater than zero
  - result_balance — NUMERIC(11,2), nonnegative, defaults to 0.00
  - transfer_id — TEXT, nullable; shared UUID for paired transactions in the application
  - created_at — TIMESTAMPTZ, defaults to current timestamp
Relationships
- Customers → Accounts (1:M)
- Accounts → Transactions (1:M)
- Accounts → Transactions through other_account_id (1:M, optional on transaction)
- Employees → Transactions (1:M, optional on transaction)
Transaction Rules
- DEPOSIT / WITHDRAWAL
  - No secondary account or transfer ID
  - Initiating employee is optional under the schema
- TRANSFER_IN / TRANSFER_OUT
  - Requires a secondary account different from the primary account
  - Requires a transfer ID
  - No initiating employee
- WIRE_IN / WIRE_OUT
  - Requires a secondary account different from the primary account
  - Requires a transfer ID and initiating employee
- Incoming and outgoing records share a transfer ID; the schema does not itself enforce pairing or UUID format.