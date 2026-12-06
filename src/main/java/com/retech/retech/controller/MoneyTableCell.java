package com.retech.retech.controller;

import com.retech.retech.util.MoneyUtil;
import javafx.scene.control.TableCell;

/**
 * Table cell that shows an amount as "15,000.00". Reused by every table with a price column.
 *
 * @param <S> the row type of the table
 */
public class MoneyTableCell<S> extends TableCell<S, Double> {

    @Override
    protected void updateItem(Double amount, boolean empty) {
        super.updateItem(amount, empty);
        // Empty rows show nothing; a row with no amount (e.g. not invoiced yet) shows "-".
        setText(empty ? null : amount == null ? "-" : MoneyUtil.format(amount));
    }
}
