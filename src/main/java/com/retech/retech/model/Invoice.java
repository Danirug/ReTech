package com.retech.retech.model;

import java.time.LocalDateTime;

/**
 * A paid invoice for a repair. All amounts are stored as they were at payment time.
 */
public class Invoice {

    private final String invoiceId;
    private final String repairId;
    private final double partsTotal;
    private final double serviceCharge;
    private final double grandTotal;
    private final PaymentMethod paymentMethod;
    private final double amountPaid;
    private final double changeGiven;
    private final LocalDateTime paidAt;

    public Invoice(String invoiceId, String repairId, double partsTotal, double serviceCharge, double grandTotal,
                   PaymentMethod paymentMethod, double amountPaid, double changeGiven, LocalDateTime paidAt) {
        this.invoiceId = invoiceId;
        this.repairId = repairId;
        this.partsTotal = partsTotal;
        this.serviceCharge = serviceCharge;
        this.grandTotal = grandTotal;
        this.paymentMethod = paymentMethod;
        this.amountPaid = amountPaid;
        this.changeGiven = changeGiven;
        this.paidAt = paidAt;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getRepairId() {
        return repairId;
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

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public double getChangeGiven() {
        return changeGiven;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
