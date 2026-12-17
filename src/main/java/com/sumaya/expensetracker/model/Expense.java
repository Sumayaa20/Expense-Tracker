package com.sumaya.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * One expense record. Amounts use BigDecimal in Java and are stored as whole
 * cents (sen) in the database, which avoids floating-point rounding errors.
 */
public class Expense {
    private int id;               // 0 until the record has been saved
    private LocalDate date;
    private String description;
    private Category category;
    private BigDecimal amount;
    private String note;

    public Expense(int id, LocalDate date, String description, Category category,
                   BigDecimal amount, String note) {
        this.id = id;
        this.date = Objects.requireNonNull(date);
        this.description = Objects.requireNonNull(description);
        this.category = Objects.requireNonNull(category);
        this.amount = Objects.requireNonNull(amount);
        this.note = note == null ? "" : note;
    }

    /** Creates a new, not-yet-saved expense. */
    public Expense(LocalDate date, String description, Category category, BigDecimal amount, String note) {
        this(0, date, description, category, amount, note);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note == null ? "" : note; }
}
