package com.retech.retech.model;

/**
 * A spare part allocated to a repair. unitPrice is the price recorded at allocation time,
 * so the invoice keeps the historical price even if the part's current price changes later.
 */
public class PartAllocation {

    private final int allocationId;
    private final String repairId;
    private final String partId;
    private final String partName;
    private final int quantity;
    private final double unitPrice;

    public PartAllocation(int allocationId, String repairId, String partId, String partName,
                          int quantity, double unitPrice) {
        this.allocationId = allocationId;
        this.repairId = repairId;
        this.partId = partId;
        this.partName = partName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getAllocationId() {
        return allocationId;
    }

    public String getRepairId() {
        return repairId;
    }

    public String getPartId() {
        return partId;
    }

    public String getPartName() {
        return partName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    /** Business rule: line total = quantity x recorded unit price. */
    public double getLineTotal() {
        return quantity * unitPrice;
    }
}
