package com.sumaya.expensetracker.dao;

import com.sumaya.expensetracker.db.DatabaseManager;
import com.sumaya.expensetracker.model.Category;
import com.sumaya.expensetracker.model.Expense;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** JDBC implementation of {@link ExpenseDAO} backed by SQLite. All queries use PreparedStatements. */
public class SqliteExpenseDAO implements ExpenseDAO {

    private final DatabaseManager db;

    public SqliteExpenseDAO(DatabaseManager db) {
        this.db = db;
    }

    @Override
    public void add(Expense e) throws DataAccessException {
        String sql = "INSERT INTO expenses (expense_date, description, category, amount_cents, note) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindFields(ps, e);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not save the expense.", ex);
        }
    }

    @Override
    public void update(Expense e) throws DataAccessException {
        String sql = "UPDATE expenses SET expense_date = ?, description = ?, category = ?, "
                   + "amount_cents = ?, note = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindFields(ps, e);
            ps.setInt(6, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Could not update the expense.", ex);
        }
    }

    @Override
    public void delete(int id) throws DataAccessException {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM expenses WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Could not delete the expense.", ex);
        }
    }

    @Override
    public List<Expense> find(YearMonth month, Category category) throws DataAccessException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, expense_date, description, category, amount_cents, note FROM expenses WHERE 1 = 1");
        List<String> params = new ArrayList<>();
        if (month != null) {
            sql.append(" AND substr(expense_date, 1, 7) = ?");
            params.add(month.toString());
        }
        if (category != null) {
            sql.append(" AND category = ?");
            params.add(category.name());
        }
        sql.append(" ORDER BY expense_date DESC, id DESC");

        List<Expense> result = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setString(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Expense(
                            rs.getInt("id"),
                            LocalDate.parse(rs.getString("expense_date")),
                            rs.getString("description"),
                            parseCategory(rs.getString("category")),
                            fromCents(rs.getLong("amount_cents")),
                            rs.getString("note")));
                }
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not load expenses.", ex);
        }
        return result;
    }

    @Override
    public Map<Category, BigDecimal> totalsByCategory(YearMonth month) throws DataAccessException {
        String sql = "SELECT category, SUM(amount_cents) AS total FROM expenses"
                   + (month != null ? " WHERE substr(expense_date, 1, 7) = ?" : "")
                   + " GROUP BY category";
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (month != null) ps.setString(1, month.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totals.merge(parseCategory(rs.getString("category")),
                                 fromCents(rs.getLong("total")), BigDecimal::add);
                }
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not calculate the summary.", ex);
        }
        return totals;
    }

    @Override
    public List<YearMonth> monthsWithExpenses() throws DataAccessException {
        String sql = "SELECT DISTINCT substr(expense_date, 1, 7) AS ym FROM expenses ORDER BY ym DESC";
        List<YearMonth> months = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) months.add(YearMonth.parse(rs.getString("ym")));
        } catch (SQLException ex) {
            throw new DataAccessException("Could not load months.", ex);
        }
        return months;
    }

    // ---- helpers ---------------------------------------------------------

    private static void bindFields(PreparedStatement ps, Expense e) throws SQLException {
        ps.setString(1, e.getDate().toString());
        ps.setString(2, e.getDescription());
        ps.setString(3, e.getCategory().name());
        ps.setLong(4, toCents(e.getAmount()));
        ps.setString(5, e.getNote());
    }

    static long toCents(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }

    static BigDecimal fromCents(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }

    private static Category parseCategory(String name) {
        try {
            return Category.valueOf(name);
        } catch (IllegalArgumentException ex) {
            return Category.OTHER; // unknown value in the file: don't crash
        }
    }
}
