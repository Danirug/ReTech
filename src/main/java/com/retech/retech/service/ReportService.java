package com.retech.retech.service;

import com.retech.retech.dao.ReportDAO;
import com.retech.retech.dao.SparePartDAO;
import com.retech.retech.model.CompletedRepair;
import com.retech.retech.model.PaymentMethod;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.model.RevenueSummary;
import com.retech.retech.model.SparePart;
import com.retech.retech.util.MoneyUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Report calculations. Revenue is the sum of paid invoice grand totals; change given is
 * not revenue, so amount_paid is never used here.
 */
public class ReportService {

    private final ReportDAO reportDAO = new ReportDAO();
    private final SparePartDAO sparePartDAO = new SparePartDAO();

    public void validateRange(LocalDate from, LocalDate to) throws ValidationException {
        if (from == null || to == null) {
            throw new ValidationException("Please select both a start date and an end date.");
        }
        if (from.isAfter(to)) {
            throw new ValidationException("The start date cannot be after the end date.");
        }
    }

    public List<CompletedRepair> getCompletedRepairs(LocalDate from, LocalDate to)
            throws ValidationException, SQLException {
        validateRange(from, to);
        return reportDAO.findPaidBetween(from, to);
    }

    public RevenueSummary summarize(List<CompletedRepair> completed) {
        double total = 0;
        double parts = 0;
        double service = 0;
        double cash = 0;
        double card = 0;
        for (CompletedRepair repair : completed) {
            total += repair.getGrandTotal();
            parts += repair.getPartsTotal();
            service += repair.getServiceCharge();
            if (repair.getPaymentMethod() == PaymentMethod.CASH) {
                cash += repair.getGrandTotal();
            } else {
                card += repair.getGrandTotal();
            }
        }
        return new RevenueSummary(completed.size(), MoneyUtil.round(total), MoneyUtil.round(parts),
                MoneyUtil.round(service), MoneyUtil.round(cash), MoneyUtil.round(card));
    }

    public Map<RepairStatus, Integer> countRepairsByStatus(LocalDate from, LocalDate to)
            throws ValidationException, SQLException {
        validateRange(from, to);
        return reportDAO.countByStatus(from, to);
    }

    /** Parts at or below their reorder level. */
    public List<SparePart> getLowStockParts() throws SQLException {
        List<SparePart> lowStock = new ArrayList<>();
        for (SparePart part : sparePartDAO.findAll()) {
            if (part.isLowStock()) {
                lowStock.add(part);
            }
        }
        return lowStock;
    }
}
