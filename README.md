<p align="center"><img src="docs/assets/banner.svg" alt="Galaxy Inc., a business management desktop app" width="100%"></p>

Galaxy Inc. is a desktop app that brings inventory, sales, customer orders, bookings, employee records and payroll into one place.

> **About this project:** This is a rebuilt portfolio demonstration of an earlier Java and JavaFX project whose source code was lost. Its features were chosen during the rebuild and may not match the original. It was built with AI assistance, and all data is made up.

<p align="center"><img src="docs/assets/divider.svg" alt="" width="100%"></p>

## Features

| Who | What they can do |
| :-- | :-- |
| **Customers** | Create an account, order products, book services, view and cancel their own orders and bookings |
| **Staff** | View the dashboard, manage inventory, record counter sales, complete orders, confirm bookings |
| **Admins** | Everything staff can do, plus employees, payslips and accounts |

Stock is updated in a single database transaction, so an order that cannot be filled saves nothing. A service time slot cannot be booked twice.

## Technology stack

| Layer | Tools |
| :-- | :-- |
| Interface | Java 17, JavaFX 21, CSS |
| Database | MySQL with JDBC |
| Build and tests | Maven, JUnit 5, GitHub Actions |

## Architecture

```mermaid
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#FCE8EE','primaryBorderColor':'#D9849C','primaryTextColor':'#4F4855','lineColor':'#8E8792','secondaryColor':'#EEE9F8','tertiaryColor':'#FFF8F0'}}}%%
flowchart LR
    A[JavaFX screens] --> B[Services: rules and role checks]
    B --> C[Database helper: JDBC and transactions]
    C --> D[(MySQL)]
```

## Installation

You need JDK 17 or newer, Maven and MySQL 8.

1. Create a database and a user:

   ```sql
   CREATE DATABASE galaxyinc CHARACTER SET utf8mb4;
   CREATE USER 'galaxyinc'@'localhost' IDENTIFIED BY 'choose-a-password';
   GRANT ALL ON galaxyinc.* TO 'galaxyinc'@'localhost';
   ```

2. Load the tables and sample data:

   ```bash
   mysql -u root -p galaxyinc < database/schema.sql
   mysql -u root -p galaxyinc < database/seed.sql
   ```

3. Copy `db.properties.example` to `db.properties` and enter your database password.
4. Start the app from the project folder:

   ```bash
   mvn javafx:run
   ```

The first launch asks you to create the administrator account. The admin then creates staff accounts, and customers register from the sign-in screen.

## Tests

```bash
mvn test
```

Database tests are skipped unless `GALAXY_TEST_URL`, `GALAXY_TEST_USER` and `GALAXY_TEST_PASSWORD` are set. **They drop the tables first, so point them at an empty test database.**

## Project structure

```text
src/main/java/com/galaxyinc/
├── db/          connection and transactions
├── model/       data records
├── security/    password hashing
├── service/     business rules and database queries
└── ui/          JavaFX screens
src/main/resources/   stylesheet
src/test/java/        rule and database tests
database/             schema and sample data
```

## Limitations

- This is a demonstration, not a production system.
- The desktop app connects straight to the database, so anyone with `db.properties` could bypass its role checks. A real deployment would put a server in between.
- Payroll uses a simple formula and does not compute government contributions or tax.
- There are no online payments, password reset or receipts.
