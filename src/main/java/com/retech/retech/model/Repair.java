package com.retech.retech.model;

import java.time.LocalDate;
import java.util.List;

/**
 * A device brought in for repair. Intake details are fixed when the repair is registered;
 * diagnosis, service charge, notes and status are updated while the repair is worked on.
 */
public class Repair {

    public static final List<String> DEVICE_TYPES = List.of(
            "Mobile Phone", "Laptop", "Tablet", "Desktop PC", "Smartwatch", "Game Console", "Other");

    // Fictional technicians for the demo.
    public static final List<String> TECHNICIANS = List.of(
            "Kasun Jayasinghe", "Dilani Fernando", "Ravi Kumar", "Shehan Wijesinghe");

    private final String repairId;
    private final String customerId;
    private final String deviceType;
    private final String brand;
    private final String model;
    private final String serialNumber;
    private final String reportedFault;
    private final LocalDate receivedDate;
    private final LocalDate estimatedCompletionDate;
    private final String technician;
    private final double estimatedCharge;

    private String customerName;
    private String diagnosis;
    private Double serviceCharge; // null until the final charge is set
    private String technicianNotes;
    private RepairStatus status = RepairStatus.RECEIVED;
    private String invoiceId; // null until the repair has been invoiced and paid
    private Double invoiceTotal; // grand total of the invoice, null until paid

    public Repair(String repairId, String customerId, String deviceType, String brand, String model,
                  String serialNumber, String reportedFault, LocalDate receivedDate,
                  LocalDate estimatedCompletionDate, String technician, double estimatedCharge) {
        this.repairId = repairId;
        this.customerId = customerId;
        this.deviceType = deviceType;
        this.brand = brand;
        this.model = model;
        this.serialNumber = serialNumber;
        this.reportedFault = reportedFault;
        this.receivedDate = receivedDate;
        this.estimatedCompletionDate = estimatedCompletionDate;
        this.technician = technician;
        this.estimatedCharge = estimatedCharge;
    }

    public String getRepairId() {
        return repairId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public String getReportedFault() {
        return reportedFault;
    }

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public LocalDate getEstimatedCompletionDate() {
        return estimatedCompletionDate;
    }

    public String getTechnician() {
        return technician;
    }

    public double getEstimatedCharge() {
        return estimatedCharge;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public Double getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(Double serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public String getTechnicianNotes() {
        return technicianNotes;
    }

    public void setTechnicianNotes(String technicianNotes) {
        this.technicianNotes = technicianNotes;
    }

    public RepairStatus getStatus() {
        return status;
    }

    public void setStatus(RepairStatus status) {
        this.status = status;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public boolean isInvoiced() {
        return invoiceId != null;
    }

    public Double getInvoiceTotal() {
        return invoiceTotal;
    }

    public void setInvoiceTotal(Double invoiceTotal) {
        this.invoiceTotal = invoiceTotal;
    }

    /** e.g. "Apple iPhone 12 (Mobile Phone)" */
    public String getDevice() {
        return brand + " " + model + " (" + deviceType + ")";
    }

    /**
     * Search used by the repair tables: matches repair ID, customer (ID or name) or
     * device (brand, model, type, serial number).
     *
     * @param keyword lower-case search text; blank matches everything
     */
    public boolean matchesKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        return repairId.toLowerCase().contains(keyword)
                || customerId.toLowerCase().contains(keyword)
                || (customerName != null && customerName.toLowerCase().contains(keyword))
                || getDevice().toLowerCase().contains(keyword)
                || (serialNumber != null && serialNumber.toLowerCase().contains(keyword));
    }

    /** Shown when a repair is listed in a ComboBox, e.g. "R0001 - Apple iPhone 12 - Nimal Perera". */
    @Override
    public String toString() {
        return repairId + " - " + brand + " " + model + (customerName != null ? " - " + customerName : "");
    }
}
