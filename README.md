# Invoice & Ledger Management System

A Java 21 Swing desktop application for managing customers, invoices, payments and ledgers with MySQL persistence and PDF invoice generation.

## Tech Stack
- Java 21
- Maven
- Java Swing (MVC)
- MySQL 8 + JDBC (PreparedStatement)
- iText 7 (PDF)

## Project Structure
```
InvoiceLedgerSystem/
├── pom.xml
├── README.md
├── sql/database.sql
└── src/main/java/com/ils/
    ├── database/DatabaseConnection.java
    ├── model/       (Customer, Invoice, InvoiceItem, Payment)
    ├── dao/         (CustomerDAO, InvoiceDAO, PaymentDAO)
    ├── service/     (InvoiceService, LedgerService)
    ├── ui/          (LoginFrame, DashboardFrame, CustomerFrame,
    │                 InvoiceFrame, PaymentFrame, LedgerFrame)
    └── util/        (InvoiceNumberGenerator, PDFGenerator)
```

## Setup

1. **Install MySQL 8** and create the database:
   ```bash
   mysql -u root -p < sql/database.sql
   ```

2. **Configure DB credentials** in `src/main/java/com/ils/database/DatabaseConnection.java`
   (defaults: `jdbc:mysql://localhost:3306/invoice_ledger`, user `root`, password `root`).

3. **Build**:
   ```bash
   mvn clean package
   ```

4. **Run**:
   ```bash
   java -jar target/InvoiceLedgerSystem-1.0.0.jar
   ```
   Or import into IntelliJ IDEA / Eclipse as a Maven project and run `com.ils.ui.LoginFrame`.

## Default Login
- Username: `admin`
- Password: `admin`

## Features
- Customer CRUD with search
- Invoice creation (multi-item) with auto invoice number and PDF export
- Payment recording
- Ledger per customer with running balance
- Dashboard with counts and outstanding balance
- Search invoices by number or customer name
