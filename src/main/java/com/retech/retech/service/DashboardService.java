package com.retech.retech.service;

import com.retech.retech.dao.CustomerDAO;
import com.retech.retech.dao.RepairDAO;
import com.retech.retech.model.DashboardStats;
import com.retech.retech.model.Repair;
import com.retech.retech.model.RepairStatus;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calculates the dashboard figures from the saved records.
 * "Active" repairs are those still being worked on: Received, Diagnosing or In Progress.
 */
public class DashboardService {

    private static final int RECENT_REPAIR_COUNT = 8;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RepairDAO repairDAO = new RepairDAO();
    private final ReportService reportService = new ReportService();

    public DashboardStats getStats() throws SQLException, ValidationException {
        int active = 0;
        int ready = 0;
        for (Repair repair : repairDAO.findAll()) {
            RepairStatus status = repair.getStatus();
            if (status == RepairStatus.RECEIVED || status == RepairStatus.DIAGNOSING
                    || status == RepairStatus.IN_PROGRESS) {
                active++;
            } else if (status == RepairStatus.READY_FOR_COLLECTION) {
                ready++;
            }
        }
        LocalDate today = LocalDate.now();
        double todayRevenue = reportService.summarize(reportService.getCompletedRepairs(today, today)).totalRevenue();
        return new DashboardStats(customerDAO.findAll().size(), active, ready,
                reportService.getLowStockParts().size(), todayRevenue);
    }

    /** The newest repairs (findAll returns them newest first). */
    public List<Repair> getRecentRepairs() throws SQLException {
        List<Repair> all = repairDAO.findAll();
        return all.subList(0, Math.min(RECENT_REPAIR_COUNT, all.size()));
    }

    /** Number of repairs in each status, across all repairs. */
    public Map<RepairStatus, Integer> getStatusSummary() throws SQLException {
        Map<RepairStatus, Integer> counts = new LinkedHashMap<>();
        for (RepairStatus status : RepairStatus.values()) {
            counts.put(status, 0);
        }
        for (Repair repair : repairDAO.findAll()) {
            counts.merge(repair.getStatus(), 1, Integer::sum);
        }
        return counts;
    }
}
