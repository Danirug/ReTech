package com.retech.retech.service;

import com.retech.retech.dao.RepairDAO;
import com.retech.retech.model.Customer;
import com.retech.retech.model.Repair;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.util.Validator;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Business rules for repairs: registration, detail updates and status changes.
 */
public class RepairService {

    private final RepairDAO repairDAO = new RepairDAO();

    /** The ID the next registered repair will get, shown on the registration form. */
    public String previewNextId() throws SQLException {
        return repairDAO.nextId();
    }

    public List<Repair> getAllRepairs() throws SQLException {
        return repairDAO.findAll();
    }

    /**
     * Validates the intake details and saves a new repair with status Received.
     * Rules: a registered customer must be selected, the received date cannot be in the future,
     * and the estimated completion date cannot be earlier than the received date.
     */
    public Repair registerRepair(Customer customer, String deviceType, String brand, String model,
                                 String serialNumber, String reportedFault, LocalDate receivedDate,
                                 LocalDate estimatedCompletionDate, String technician, String estimatedCharge)
            throws ValidationException, SQLException {
        Validator.requireSelection(customer, "a customer");
        Validator.requireSelection(deviceType, "a device type");
        String cleanBrand = Validator.requireText(brand, "Brand");
        String cleanModel = Validator.requireText(model, "Model");
        String cleanFault = Validator.requireText(reportedFault, "Reported fault");
        Validator.requireSelection(receivedDate, "the received date");
        Validator.requireSelection(estimatedCompletionDate, "the estimated completion date");
        Validator.requireSelection(technician, "a technician");
        double charge = Validator.requireNonNegativeAmount(estimatedCharge, "Estimated service charge");

        if (receivedDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Received date cannot be in the future.");
        }
        if (estimatedCompletionDate.isBefore(receivedDate)) {
            throw new ValidationException("Estimated completion date cannot be earlier than the received date.");
        }

        Repair repair = new Repair(repairDAO.nextId(), customer.getCustomerId(), deviceType, cleanBrand, cleanModel,
                Validator.optionalText(serialNumber), cleanFault, receivedDate, estimatedCompletionDate,
                technician, charge);
        repair.setCustomerName(customer.getFullName());
        repairDAO.insert(repair);
        return repair;
    }

    /** Whether diagnosis, service charge and notes can still be edited. */
    public boolean canEditDetails(Repair repair) {
        return !repair.getStatus().isClosed() && !repair.isInvoiced();
    }

    /**
     * The statuses offered in the "New status" dropdown: the next step in the sequence,
     * plus Cancelled while the repair has not been invoiced.
     */
    public List<RepairStatus> getAllowedNextStatuses(Repair repair) {
        List<RepairStatus> allowed = new ArrayList<>();
        RepairStatus next = repair.getStatus().next();
        if (next != null) {
            allowed.add(next);
        }
        if (!repair.getStatus().isClosed() && !repair.isInvoiced()) {
            allowed.add(RepairStatus.CANCELLED);
        }
        return allowed;
    }

    /** Saves the diagnosis, final service charge (blank = not set yet) and technician notes. */
    public void updateDetails(String repairId, String diagnosis, String serviceCharge, String technicianNotes)
            throws ValidationException, SQLException {
        Repair current = findRepair(repairId);
        if (current.getStatus().isClosed()) {
            throw new ValidationException("Repair " + repairId + " is " + current.getStatus()
                    + " and can no longer be changed.");
        }
        if (repairDAO.hasInvoice(repairId)) {
            throw new ValidationException("Repair " + repairId + " has already been invoiced, so its details are locked.");
        }
        Double charge = Validator.optionalText(serviceCharge) == null
                ? null
                : Validator.requireNonNegativeAmount(serviceCharge, "Service charge");
        repairDAO.updateDetails(repairId, Validator.optionalText(diagnosis), charge,
                Validator.optionalText(technicianNotes));
    }

    /**
     * Moves a repair to a new status, enforcing the business rules. The current status is
     * re-read from the database so the rules are checked against saved data.
     *
     * @return the number of part units returned to stock (only non-zero when cancelling)
     */
    public int updateStatus(String repairId, RepairStatus newStatus) throws ValidationException, SQLException {
        Validator.requireSelection(newStatus, "a new status");
        Repair current = findRepair(repairId);
        RepairStatus currentStatus = current.getStatus();

        if (currentStatus.isClosed()) {
            throw new ValidationException("Repair " + repairId + " is " + currentStatus + " and cannot be changed.");
        }

        boolean invoiced = repairDAO.hasInvoice(repairId);

        if (newStatus == RepairStatus.CANCELLED) {
            if (invoiced) {
                throw new ValidationException("Repair " + repairId + " has been invoiced and can no longer be cancelled.");
            }
            return repairDAO.cancelRepair(repairId);
        }

        if (newStatus != currentStatus.next()) {
            throw new ValidationException("Status can only move from " + currentStatus + " to "
                    + currentStatus.next() + " (or Cancelled).");
        }
        if (newStatus == RepairStatus.COLLECTED && !invoiced) {
            throw new ValidationException("Repair " + repairId
                    + " can only be collected after full payment. Create and pay the invoice first.");
        }
        repairDAO.updateStatus(repairId, newStatus);
        return 0;
    }

    private Repair findRepair(String repairId) throws ValidationException, SQLException {
        return repairDAO.findById(repairId)
                .orElseThrow(() -> new ValidationException("Repair " + repairId + " was not found."));
    }
}
