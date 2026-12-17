package com.sumaya.expensetracker;

import com.sumaya.expensetracker.dao.SqliteExpenseDAO;
import com.sumaya.expensetracker.db.DatabaseManager;
import com.sumaya.expensetracker.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }
            try {
                DatabaseManager db = DatabaseManager.createDefault();
                db.initialise();
                new MainFrame(new SqliteExpenseDAO(db)).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Could not open the expense database:\n" + ex.getMessage(),
                        "Expense Tracker", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
