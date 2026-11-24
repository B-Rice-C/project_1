## Notes or changes   

## TODO

- JUnit testing
- note/
- audit/
- config/
- docs/
- src/main/resources/

## Suggested Architecture (From Requirements)

Example using the customer feature:

- Customer.java - Model layer
- CustomerDao.java - Data Access layer
- JdbcCustomerDao.java - Data Access layer
- CustomerService.java - Service layer
- CustomerMenu.java - Presentation layer
- Configuration layer - Don't know how that is going to look yet.

## File Structure

- docs/
  - ...
- src/
  - main/
    - resources/
      - ...
    - java/com/banking/
      - Main.java
      - config/ - Configuration layer
        - ...
      - model/ - Model layer
        - Customer.java
        - Employee.java
        - Account.java
        - Transaction.java
      - dao/ - Data Access layer
        - CustomerDao.java
        - EmployeeDao.java
        - AccountDao.java
        - TransactionDao.java
        - sql/ - PostgreSQL implementations
          - JdbcCustomerDao.java
          - JdbcEmployeeDao.java
          - JdbcAccountDao.java
          - JdbcTransactionDao.java
        - mongo/ - MongoDB implementations
          - ...
      - service/ - Service layer
        - CustomerService.java
        - EmployeeService.java
        - AccountService.java
        - TransactionService.java
      - menu/ - Presentation layer
        - CustomerMenu.java
        - EmployeeMenu.java
        - AccountMenu.java
        - TransactionMenu.java
      - exception/
        - Only shared and custom exceptions.
  - test/
    - java/com/bank/
      - ...

## Architecture Notes

- **Model:** Represents application data using Java classes.
- **DAO:** Defines database operations through interfaces.
- **SQL implementations:** Use JDBC to interact with PostgreSQL.
- **MongoDB implementations:** Use the MongoDB Java Driver to interact with MongoDB.
- **Service:** Handles business logic, validation, permissions, and banking operations.
- **Menu:** Handles console input and output without directly accessing databases.
- **Configuration:** Manages database connections, external settings, and dependency creation.
- **Exception:** Contains custom exceptions used throughout the application.

## Database Transaction Notes

- Account balances and transaction records must be updated together.
- Account and transaction DAOs must participate in the same JDBC transaction when transferring money.
- If any part of a transfer fails, PostgreSQL must roll back all changes.
- The service layer should depend on DAO interfaces rather than JDBC classes.
- MongoDB logging failures must not undo completed PostgreSQL banking transactions.