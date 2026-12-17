package com.sumaya.expensetracker.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens the SQLite database file and creates the schema on first run.
 * The file lives in the user's home folder so data is kept between sessions.
 */
public class DatabaseManager {

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS expenses (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                expense_date TEXT    NOT NULL,              -- ISO date, e.g. 2026-11-19
                description  TEXT    NOT NULL,
                category     TEXT    NOT NULL,              -- Category enum name
                amount_cents INTEGER NOT NULL CHECK (amount_cents > 0),
                note         TEXT    NOT NULL DEFAULT '',
                created_at   TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
            )""";

    private static final String INDEX =
            "CREATE INDEX IF NOT EXISTS idx_expenses_date ON expenses(expense_date)";

    private final String url;

    public DatabaseManager(Path dbFile) {
        this.url = "jdbc:sqlite:" + dbFile.toAbsolutePath();
    }

    /** Default location: ~/.expense-tracker/expenses.db */
    public static DatabaseManager createDefault() throws Exception {
        Path dir = Path.of(System.getProperty("user.home"), ".expense-tracker");
        Files.createDirectories(dir);
        return new DatabaseManager(dir.resolve("expenses.db"));
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    public void initialise() throws SQLException {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute(SCHEMA);
            st.execute(INDEX);
        }
    }

    public String getUrl() { return url; }
}
