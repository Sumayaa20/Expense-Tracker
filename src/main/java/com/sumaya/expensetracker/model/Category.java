package com.sumaya.expensetracker.model;

import java.awt.Color;

/** Fixed set of spending categories, each with a colour used in the summary chart. */
public enum Category {
    FOOD("Food & Dining", new Color(0xE07A5F)),
    TRANSPORT("Transport", new Color(0x3D85C6)),
    HOUSING("Housing & Rent", new Color(0x81B29A)),
    UTILITIES("Bills & Utilities", new Color(0xF2CC8F)),
    SHOPPING("Shopping", new Color(0xB565A7)),
    ENTERTAINMENT("Entertainment", new Color(0x4ECDC4)),
    HEALTH("Health", new Color(0xD64550)),
    EDUCATION("Education", new Color(0x6A5ACD)),
    OTHER("Other", new Color(0x9E9E9E));

    private final String label;
    private final Color color;

    Category(String label, Color color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() { return label; }

    public Color getColor() { return color; }

    @Override
    public String toString() { return label; }
}
