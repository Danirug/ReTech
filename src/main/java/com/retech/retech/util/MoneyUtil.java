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
}
