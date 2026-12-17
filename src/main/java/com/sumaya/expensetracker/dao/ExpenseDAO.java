package com.sumaya.expensetracker.dao;

import com.sumaya.expensetracker.model.Category;
import com.sumaya.expensetracker.model.Expense;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/** Data-access operations for expenses. The UI depends only on this interface. */
public interface ExpenseDAO {

    /** Inserts the expense and sets its generated id. */
    void add(Expense expense) throws DataAccessException;

    void update(Expense expense) throws DataAccessException;

    void delete(int id) throws DataAccessException;

    /**
     * Returns expenses newest first.
     * @param month    only this month, or null for all months
     * @param category only this category, or null for all categories
     */
    List<Expense> find(YearMonth month, Category category) throws DataAccessException;

    /** Total spent per category (categories with no spending are left out). Month may be null. */
    Map<Category, BigDecimal> totalsByCategory(YearMonth month) throws DataAccessException;

    /** Every month that has at least one expense, newest first. */
    List<YearMonth> monthsWithExpenses() throws DataAccessException;
}
