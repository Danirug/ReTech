package com.retech.retech.service;

import com.retech.retech.dao.PartAllocationDAO;
import com.retech.retech.dao.RepairDAO;
import com.retech.retech.dao.SparePartDAO;
import com.retech.retech.model.PartAllocation;
import com.retech.retech.model.Repair;
import com.retech.retech.model.SparePart;
import com.retech.retech.util.Validator;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Business rules for allocating spare parts to repairs.
 * Parts can only be added to or removed from active repairs (not Collected, Cancelled or invoiced).
 */
public class AllocationService {

    private final PartAllocationDAO allocationDAO = new PartAllocationDAO();
    private final RepairDAO repairDAO = new RepairDAO();
    private final SparePartDAO sparePartDAO = new SparePartDAO();

    /** Repairs that can still receive parts. */
    public List<Repair> getActiveRepairs() throws SQLException {
        List<Repair> active = new ArrayList<>();
        for (Repair repair : repairDAO.findAll()) {
            if (isActive(repair)) {
                active.add(repair);
            }
        }
        return active;
    }

    /** Parts that have at least one unit in stock. */
    public List<SparePart> getAvailableParts() throws SQLException {
        List<SparePart> available = new ArrayList<>();
        for (SparePart part : sparePartDAO.findAll()) {
            if (part.getStockQuantity() > 0) {
                available.add(part);
            }
        }
        return available;
    }

    public List<PartAllocation> getAllocations(String repairId) throws SQLException {
        return allocationDAO.findByRepair(repairId);
    }

    /** Total spare parts cost: the sum of every line total. */
    public double calculatePartsTotal(List<PartAllocation> allocations) {
        double total = 0;
        for (PartAllocation allocation : allocations) {
            total += allocation.getLineTotal();
        }
        return total;
    }

    /**
     * Checks the input before the user is asked to confirm.
     *
     * @return the requested quantity
     */
    public int validateAllocation(Repair repair, SparePart part, String quantityText) throws ValidationException {
        Validator.requireSelection(repair, "a repair");
        Validator.requireSelection(part, "a spare part");
        int quantity = Validator.requirePositiveInt(quantityText, "Quantity");
        if (quantity > part.getStockQuantity()) {
            throw new ValidationException("Insufficient stock for " + part.getPartName() + ": requested "
                    + quantity + ", only " + part.getStockQuantity() + " available.");
        }
        return quantity;
    }

    /**
     * Allocates the part. Stock is checked again inside the database transaction, so the
     * allocation is rejected even if the stock changed after the screen was loaded.
     */
    public void allocatePart(Repair repair, SparePart part, int quantity) throws ValidationException, SQLException {
        requireActive(repair.getRepairId());
        if (!allocationDAO.allocate(repair.getRepairId(), part.getPartId(), quantity)) {
            int available = sparePartDAO.findById(part.getPartId()).map(SparePart::getStockQuantity).orElse(0);
            throw new ValidationException("Insufficient stock for " + part.getPartName() + ": requested "
                    + quantity + ", only " + available + " available.");
        }
    }

    /** Removing an allocation before invoicing returns its quantity to stock. */
    public void removeAllocation(PartAllocation allocation) throws ValidationException, SQLException {
        Validator.requireSelection(allocation, "an allocated part to remove");
        requireActive(allocation.getRepairId());
        allocationDAO.remove(allocation);
    }

    private boolean isActive(Repair repair) {
        return !repair.getStatus().isClosed() && !repair.isInvoiced();
    }

    /** Re-reads the repair so the check uses saved data, not what is on screen. */
    private void requireActive(String repairId) throws ValidationException, SQLException {
        Repair current = repairDAO.findById(repairId)
                .orElseThrow(() -> new ValidationException("Repair " + repairId + " was not found."));
        if (current.getStatus().isClosed()) {
            throw new ValidationException("Repair " + repairId + " is " + current.getStatus()
                    + ", so its parts can no longer be changed.");
        }
        if (current.isInvoiced()) {
            throw new ValidationException("Repair " + repairId + " has been invoiced, so its parts can no longer be changed.");
        }
    }
}
