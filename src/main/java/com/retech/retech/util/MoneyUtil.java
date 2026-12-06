package com.retech.retech.util;

/**
 * Formats LKR amounts consistently across tables, labels and invoices.
 */
public final class MoneyUtil {

    private MoneyUtil() {
    }

    /** e.g. 15000.5 -> "15,000.50" */
    public static String format(double amount) {
        return String.format("%,.2f", amount);
    }

    /**
     * Converts an amount to whole cents, e.g. 1500.5 -> 150050. Comparing cents avoids
     * floating-point rounding problems such as 0.1 + 0.2 != 0.3.
     */
    public static long toCents(double amount) {
        return Math.round(amount * 100);
    }

    /** Rounds to 2 decimal places. */
    public static double round(double amount) {
        return toCents(amount) / 100.0;
    }
}
