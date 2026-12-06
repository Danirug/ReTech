package com.retech.retech.service;

import com.retech.retech.dao.RepairDAO;
import com.retech.retech.model.Customer;
import com.retech.retech.model.Repair;
import com.retech.retech.util.Validator;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Business rules for repairs.
 */
public class RepairService {

    private final RepairDAO repairDAO = new RepairDAO();

    /** The ID the next registered repair will get, shown on the registration form. */
    public String previewNextId() throws SQLException {
        return repairDAO.nextId();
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
}
