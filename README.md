# Expense Tracker

A desktop app for recording and monitoring personal spending, built with **Java Swing** and **SQLite (via JDBC)**.

## Features

- **Add, edit, delete and view** expenses (date, description, category, amount, optional note)
- **9 spending categories**: Food & Dining, Transport, Housing & Rent, Bills & Utilities, Shopping, Entertainment, Health, Education, Other
- **Filter** by month and by category; click any column header to **sort**
- **Summary tab**: total spent, number of expenses, average per expense, biggest category, and a colour-coded breakdown chart with percentages
- **Saved between sessions**: data is stored in a local SQLite database
- **Input validation**: required fields, positive amounts, at most 2 decimal places
- Shortcuts: double-click a row to edit it, press **Delete** to remove it, **Enter** to save a form and **Esc** to cancel

## Requirements

- Java 17 or newer
- Maven 3.8+ (IntelliJ IDEA and VS Code's Java extension include it)

## Running it

```bash
# Run straight from source
mvn compile exec:java

# Or build a single runnable jar (with the SQLite driver bundled in)
mvn package
java -jar target/expense-tracker.jar
```

**IntelliJ IDEA:** *File → Open*, select the `pom.xml` and open it as a project. Then run `Main.java`.
**VS Code:** open the folder with the *Extension Pack for Java* installed, then run `Main.java`.

The database is created automatically at `~/.expense-tracker/expenses.db`.

## Project structure

```
src/main/java/com/sumaya/expensetracker/
├── Main.java                  Entry point: sets the look & feel, opens the database, shows the window
├── model/
│   ├── Expense.java           Expense entity
│   └── Category.java          Category enum (label + chart colour)
├── db/
│   └── DatabaseManager.java   JDBC connection and schema creation
├── dao/
│   ├── ExpenseDAO.java        Data-access interface (CRUD, filters, summaries)
│   ├── SqliteExpenseDAO.java  JDBC implementation using PreparedStatements
│   └── DataAccessException.java
└── ui/
    ├── MainFrame.java         Main window: toolbar, filters, table, tabs
    ├── ExpenseFormDialog.java Add/edit form with validation
    ├── ExpenseTableModel.java Table model with typed columns, so sorting works correctly
    ├── SummaryPanel.java      Summary figures and a custom-painted bar chart
    └── Formats.java           Shared currency and date formatting
```

## Design notes

- **Money is stored as whole cents** (`amount_cents INTEGER`) and handled as `BigDecimal` in Java. This avoids floating-point rounding errors such as `0.1 + 0.2 = 0.30000000000000004`.
- **DAO pattern**: the UI talks only to the `ExpenseDAO` interface, so the storage could be swapped (for example to MySQL) without touching any UI code.
- **PreparedStatements throughout** guard against SQL injection.
- **Summaries are calculated in SQL** (`SUM ... GROUP BY category`) rather than by looping over rows in Java.
- A `CHECK (amount_cents > 0)` constraint and an index on `expense_date` keep the data valid and make month filtering fast.

## Database schema

```sql
CREATE TABLE expenses (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    expense_date TEXT    NOT NULL,          -- ISO date: 2026-11-19
    description  TEXT    NOT NULL,
    category     TEXT    NOT NULL,          -- Category enum name
    amount_cents INTEGER NOT NULL CHECK (amount_cents > 0),
    note         TEXT    NOT NULL DEFAULT '',
    created_at   TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## Screenshots

![Expenses](screenshots/expenses.png)
![Summary](screenshots/summary.png)
![Add expense](screenshots/add-expense.png)
