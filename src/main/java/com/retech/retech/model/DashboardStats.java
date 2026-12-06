package com.retech.retech.model;

/**
 * Numbers shown on the dashboard summary cards.
 */
public record DashboardStats(int totalCustomers, int activeRepairs, int readyForCollection,
                             int lowStockParts, double todayRevenue) {
}
