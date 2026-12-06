package com.retech.retech.util;

import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Makes every DatePicker show dates as yyyy-MM-dd, the same format used in the tables
 * and the database, instead of the computer's regional format.
 */
public final class DateUtil {

    public static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private DateUtil() {
    }

    public static void useIsoFormat(DatePicker... pickers) {
        for (DatePicker picker : pickers) {
            picker.setConverter(new StringConverter<>() {
                @Override
                public String toString(LocalDate date) {
                    return date == null ? "" : ISO.format(date);
                }

                @Override
                public LocalDate fromString(String text) {
                    return text == null || text.isBlank() ? null : LocalDate.parse(text.trim(), ISO);
                }
            });
            if (picker.getPromptText() == null || picker.getPromptText().isEmpty()) {
                picker.setPromptText("yyyy-mm-dd");
            }
        }
    }
}
