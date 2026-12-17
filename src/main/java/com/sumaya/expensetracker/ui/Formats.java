package com.sumaya.expensetracker.ui;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Shared display formats so every screen shows money and dates the same way. */
final class Formats {
    static final String CURRENCY = "RM";
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    static final DateTimeFormatter INPUT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    private Formats() {}

    static String money(BigDecimal amount) {
        return CURRENCY + " " + new DecimalFormat("#,##0.00").format(amount);
    }

    static String month(YearMonth ym) {
        return ym == null ? "All months" : ym.format(MONTH);
    }
}
