package com.retech.retech.model;

/**
 * Totals for the revenue report. A record is a compact immutable class: Java generates the
 * constructor, the getters (e.g. totalRevenue()), equals and toString automatically.
 */
public record RevenueSummary(int paidRepairs, double totalRevenue, double partsRevenue, double serviceRevenue,
                             double cashRevenue, double cardRevenue) {
}
