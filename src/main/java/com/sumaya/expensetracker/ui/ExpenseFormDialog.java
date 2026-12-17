package com.sumaya.expensetracker.ui;

import com.sumaya.expensetracker.model.Category;
import com.sumaya.expensetracker.model.Expense;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/** Modal form used for both adding and editing an expense. */
class ExpenseFormDialog extends JDialog {

    private static final int MAX_DESCRIPTION = 100;
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000");

    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
    private final JTextField descriptionField = new JTextField(24);
    private final JComboBox<Category> categoryBox = new JComboBox<>(Category.values());
    private final JTextField amountField = new JTextField(10);
    private final JTextArea noteArea = new JTextArea(3, 24);

    private final Expense existing;   // null when adding
    private Expense result;           // set when the user presses Save with valid input

    private ExpenseFormDialog(Window owner, Expense existing) {
        super(owner, existing == null ? "Add Expense" : "Edit Expense", ModalityType.APPLICATION_MODAL);
        this.existing = existing;
        buildUi();
        if (existing != null) fillFrom(existing);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Shows the form and returns the saved expense, or null if cancelled. */
    static Expense show(Component parent, Expense existing) {
        ExpenseFormDialog d = new ExpenseFormDialog(SwingUtilities.getWindowAncestor(parent), existing);
        d.setVisible(true);
        return d.result;
    }

    private void buildUi() {
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Date:", dateSpinner);
        addRow(form, c, 1, "Description:", descriptionField);
        addRow(form, c, 2, "Category:", categoryBox);
        addRow(form, c, 3, "Amount (" + Formats.CURRENCY + "):", amountField);
        addRow(form, c, 4, "Note (optional):", new JScrollPane(noteArea));

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 16, 10, 16));
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private static void addRow(JPanel p, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridy = row;
        c.gridx = 0; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        c.anchor = row == 4 ? GridBagConstraints.NORTHWEST : GridBagConstraints.WEST;
        p.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, c);
    }

    private void fillFrom(Expense e) {
        dateSpinner.setValue(Date.from(e.getDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        descriptionField.setText(e.getDescription());
        categoryBox.setSelectedItem(e.getCategory());
        amountField.setText(e.getAmount().toPlainString());
        noteArea.setText(e.getNote());
    }

    private void onSave() {
        try {
            dateSpinner.commitEdit();
        } catch (java.text.ParseException ex) {
            error("Please enter the date as YYYY-MM-DD.", dateSpinner);
            return;
        }
        LocalDate date = ((Date) dateSpinner.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();

        String description = descriptionField.getText().trim();
        if (description.isEmpty()) {
            error("Please enter a description.", descriptionField);
            return;
        }
        if (description.length() > MAX_DESCRIPTION) {
            error("Description must be " + MAX_DESCRIPTION + " characters or fewer.", descriptionField);
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            error("Amount must be a number, e.g. 12.50", amountField);
            return;
        }
        if (amount.signum() <= 0 || amount.compareTo(MAX_AMOUNT) >= 0) {
            error("Amount must be more than 0 and less than 1,000,000.", amountField);
            return;
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            error("Amount can have at most 2 decimal places.", amountField);
            return;
        }

        Category category = (Category) categoryBox.getSelectedItem();
        String note = noteArea.getText().trim();

        if (existing == null) {
            result = new Expense(date, description, category, amount, note);
        } else {
            existing.setDate(date);
            existing.setDescription(description);
            existing.setCategory(category);
            existing.setAmount(amount);
            existing.setNote(note);
            result = existing;
        }
        dispose();
    }

    private void error(String message, JComponent focus) {
        JOptionPane.showMessageDialog(this, message, "Check your input", JOptionPane.WARNING_MESSAGE);
        focus.requestFocusInWindow();
    }
}
