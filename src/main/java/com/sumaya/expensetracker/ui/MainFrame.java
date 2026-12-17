package com.sumaya.expensetracker.ui;

import com.sumaya.expensetracker.dao.DataAccessException;
import com.sumaya.expensetracker.dao.ExpenseDAO;
import com.sumaya.expensetracker.model.Category;
import com.sumaya.expensetracker.model.Expense;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

/** Main window: filter bar, expense list tab and summary tab. */
public class MainFrame extends JFrame {

    private final ExpenseDAO dao;

    private final JComboBox<YearMonth> monthFilter = new JComboBox<>();
    private final JComboBox<Category> categoryFilter = new JComboBox<>();
    private final ExpenseTableModel tableModel = new ExpenseTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel();
    private final SummaryPanel summaryPanel = new SummaryPanel();
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Delete");

    private boolean updatingFilters = false;  // stops listeners firing while combos are refilled

    public MainFrame(ExpenseDAO dao) {
        super("Expense Tracker");
        this.dao = dao;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 520));
        setSize(980, 620);
        setLocationRelativeTo(null);

        buildUi();
        reloadMonthFilter(YearMonth.now());
        refresh();
    }

    // ---- layout ----------------------------------------------------------

    private void buildUi() {
        JButton addButton = new JButton("+ Add Expense");
        addButton.addActionListener(e -> addExpense());
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());

        monthFilter.setRenderer(labelRenderer(v -> Formats.month((YearMonth) v)));
        categoryFilter.addItem(null);
        for (Category c : Category.values()) categoryFilter.addItem(c);
        categoryFilter.setRenderer(labelRenderer(v -> v == null ? "All categories" : v.toString()));
        monthFilter.addActionListener(e -> { if (!updatingFilters) refresh(); });
        categoryFilter.addActionListener(e -> { if (!updatingFilters) refresh(); });

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        toolbar.add(Box.createHorizontalStrut(24));
        toolbar.add(new JLabel("Month:"));
        toolbar.add(monthFilter);
        toolbar.add(new JLabel("Category:"));
        toolbar.add(categoryFilter);

        configureTable();
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        listPanel.add(statusLabel, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Expenses", listPanel);
        tabs.addTab("Summary", summaryPanel);

        setLayout(new BorderLayout());
        add(toolbar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private void configureTable() {
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowSorter(new TableRowSorter<>(tableModel));

        table.setDefaultRenderer(LocalDate.class, new DefaultTableCellRenderer() {
            @Override protected void setValue(Object v) {
                setText(v == null ? "" : ((LocalDate) v).format(Formats.DATE));
            }
        });
        DefaultTableCellRenderer money = new DefaultTableCellRenderer() {
            @Override protected void setValue(Object v) {
                setText(v == null ? "" : Formats.money((BigDecimal) v));
            }
        };
        money.setHorizontalAlignment(SwingConstants.RIGHT);
        table.setDefaultRenderer(BigDecimal.class, money);
        table.setDefaultRenderer(Category.class, new DefaultTableCellRenderer());

        int[] widths = {110, 260, 140, 110, 260};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) editSelected();
            }
        });
        table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "deleteRow");
        table.getActionMap().put("deleteRow", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { deleteSelected(); }
        });
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
    }

    // ---- actions ---------------------------------------------------------

    private void addExpense() {
        Expense e = ExpenseFormDialog.show(this, null);
        if (e == null) return;
        try {
            dao.add(e);
            showMonthOf(e);
            refresh();
        } catch (DataAccessException ex) {
            showError(ex);
        }
    }

    private void editSelected() {
        Expense selected = selectedExpense();
        if (selected == null) return;
        Expense e = ExpenseFormDialog.show(this, selected);
        if (e == null) return;
        try {
            dao.update(e);
            showMonthOf(e);
        } catch (DataAccessException ex) {
            showError(ex);
        }
        refresh();  // also restores the original values if the update failed
    }

    private void deleteSelected() {
        Expense selected = selectedExpense();
        if (selected == null) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + selected.getDescription() + "\" (" + Formats.money(selected.getAmount()) + ")?",
                "Delete expense", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(selected.getId());
            refresh();
        } catch (DataAccessException ex) {
            showError(ex);
        }
    }

    // ---- data loading ----------------------------------------------------

    /** Reloads the list and summary for the current filters. */
    private void refresh() {
        YearMonth month = (YearMonth) monthFilter.getSelectedItem();
        Category category = (Category) categoryFilter.getSelectedItem();
        try {
            List<Expense> expenses = dao.find(month, category);
            tableModel.setExpenses(expenses);
            BigDecimal shown = expenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            statusLabel.setText(expenses.size() + (expenses.size() == 1 ? " expense" : " expenses")
                    + "   ·   Total: " + Formats.money(shown));

            Map<Category, BigDecimal> totals = dao.totalsByCategory(month);
            int monthCount = category == null ? expenses.size() : dao.find(month, null).size();
            summaryPanel.update(month, totals, monthCount);
        } catch (DataAccessException ex) {
            showError(ex);
        }
        updateButtons();
    }

    /** Fills the month dropdown with "All months", the current month and every month that has data. */
    private void reloadMonthFilter(YearMonth select) {
        updatingFilters = true;
        try {
            TreeSet<YearMonth> months = new TreeSet<>(java.util.Comparator.reverseOrder());
            months.add(YearMonth.now());
            months.addAll(dao.monthsWithExpenses());
            monthFilter.removeAllItems();
            monthFilter.addItem(null);
            for (YearMonth m : months) monthFilter.addItem(m);
            monthFilter.setSelectedItem(select);
        } catch (DataAccessException ex) {
            showError(ex);
        } finally {
            updatingFilters = false;
        }
    }

    /** After saving, make sure the expense is visible: switch to its month if a different month is shown. */
    private void showMonthOf(Expense e) {
        YearMonth current = (YearMonth) monthFilter.getSelectedItem();
        YearMonth target = YearMonth.from(e.getDate());
        reloadMonthFilter(current == null || Objects.equals(current, target) ? current : target);
    }

    private Expense selectedExpense() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : tableModel.getExpenseAt(table.convertRowIndexToModel(viewRow));
    }

    private void updateButtons() {
        boolean selected = table.getSelectedRow() >= 0;
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private void showError(DataAccessException ex) {
        String detail = ex.getCause() != null ? "\n\nDetails: " + ex.getCause().getMessage() : "";
        JOptionPane.showMessageDialog(this, ex.getMessage() + detail, "Database error", JOptionPane.ERROR_MESSAGE);
    }

    private static ListCellRenderer<Object> labelRenderer(java.util.function.Function<Object, String> text) {
        DefaultListCellRenderer r = new DefaultListCellRenderer();
        return (list, value, index, sel, focus) ->
                r.getListCellRendererComponent(list, text.apply(value), index, sel, focus);
    }
}
