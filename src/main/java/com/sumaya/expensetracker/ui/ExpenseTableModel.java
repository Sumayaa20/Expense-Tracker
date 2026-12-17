package com.sumaya.expensetracker.ui;

import com.sumaya.expensetracker.model.Category;
import com.sumaya.expensetracker.model.Expense;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Table model for the expense list. Columns keep their real types so sorting works correctly. */
class ExpenseTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"Date", "Description", "Category", "Amount", "Note"};
    private static final Class<?>[] TYPES = {LocalDate.class, String.class, Category.class, BigDecimal.class, String.class};

    private List<Expense> expenses = new ArrayList<>();

    void setExpenses(List<Expense> expenses) {
        this.expenses = new ArrayList<>(expenses);
        fireTableDataChanged();
    }

    Expense getExpenseAt(int modelRow) {
        return expenses.get(modelRow);
    }

    @Override public int getRowCount() { return expenses.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int col) { return COLUMNS[col]; }
    @Override public Class<?> getColumnClass(int col) { return TYPES[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        Expense e = expenses.get(row);
        return switch (col) {
            case 0 -> e.getDate();
            case 1 -> e.getDescription();
            case 2 -> e.getCategory();
            case 3 -> e.getAmount();
            case 4 -> e.getNote();
            default -> null;
        };
    }
}
