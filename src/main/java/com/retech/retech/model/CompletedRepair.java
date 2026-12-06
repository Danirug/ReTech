package com.retech.retech.model;

import java.time.LocalDate;

/**
 * One row of the revenue report: a repair that has been paid, with its invoice amounts.
 */
public class CompletedRepair {

    private final String invoiceId;
    private final String repairId;
    private final String customerName;
    private final String device;
    private final LocalDate paidDate;
    private final RepairStatus status;
    private final PaymentMethod paymentMethod;
    private final double partsTotal;
    private final double serviceCharge;
    private final double grandTotal;

    public CompletedRepair(String invoiceId, String repairId, String customerName, String device, LocalDate paidDate,
                           RepairStatus status, PaymentMethod paymentMethod, double partsTotal,
                           double serviceCharge, double grandTotal) {
        this.invoiceId = invoiceId;
        this.repairId = repairId;
        this.customerName = customerName;
        this.device = device;
        this.paidDate = paidDate;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.partsTotal = partsTotal;
        this.serviceCharge = serviceCharge;
        this.grandTotal = grandTotal;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getRepairId() {
        return repairId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getDevice() {
        return device;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public RepairStatus getStatus() {
        return status;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public double getPartsTotal() {
        return partsTotal;
    }

    public double getServiceCharge() {
        return serviceCharge;
    }

    public double getGrandTotal() {
        return grandTotal;
    }
}
