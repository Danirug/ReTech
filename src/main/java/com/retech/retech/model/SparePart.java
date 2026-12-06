package com.retech.retech.model;

import java.util.List;

/**
 * A spare part kept in stock and allocated to repairs.
 */
public class SparePart {

    public static final List<String> CATEGORIES = List.of(
            "Screen", "Battery", "Charging Port", "Keyboard", "Motherboard",
            "Storage", "Memory", "Camera", "Speaker", "Power Supply", "Other");

    private final String partId;
    private final String partName;
    private final String category;
    private final String compatibleDevice;
    private final double unitPrice;
    private final int stockQuantity;
    private final int reorderLevel;

    public SparePart(String partId, String partName, String category, String compatibleDevice,
                     double unitPrice, int stockQuantity, int reorderLevel) {
        this.partId = partId;
        this.partName = partName;
        this.category = category;
        this.compatibleDevice = compatibleDevice;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
        this.reorderLevel = reorderLevel;
    }

    public String getPartId() {
        return partId;
    }

    public String getPartName() {
        return partName;
    }

    public String getCategory() {
        return category;
    }

    public String getCompatibleDevice() {
        return compatibleDevice;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    /** Business rule: a part is low on stock when quantity is at or below its reorder level. */
    public boolean isLowStock() {
        return stockQuantity <= reorderLevel;
    }

    public String getStockStatus() {
        return isLowStock() ? "Low Stock" : "In Stock";
    }

    /** Shown when a part is listed in a ComboBox, e.g. "P0001 - Screen (iPhone 12)". */
    @Override
    public String toString() {
        return partId + " - " + partName + " (" + compatibleDevice + ")";
    }
}
