package com.retech.retech.service;

import com.retech.retech.dao.CustomerDAO;
import com.retech.retech.dao.InvoiceDAO;
import com.retech.retech.dao.PartAllocationDAO;
import com.retech.retech.dao.RepairDAO;
import com.retech.retech.model.Customer;
import com.retech.retech.model.Invoice;
import com.retech.retech.model.PartAllocation;
import com.retech.retech.model.PaymentMethod;
import com.retech.retech.model.Repair;
import com.retech.retech.model.RepairStatus;
import com.retech.retech.util.MoneyUtil;
import com.retech.retech.util.Validator;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Business rules for invoicing and payment.
 * Grand total = sum of part line totals + final service charge.
 * Only full payment is accepted: Cash must cover the total (change = paid - total),
 * Card must be exactly the total.
 */
public class InvoiceService {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final RepairDAO repairDAO = new RepairDAO();
    private final PartAllocationDAO allocationDAO = new PartAllocationDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AllocationService allocationService = new AllocationService();

    /** Repairs that are Ready for Collection, whether or not they have been paid yet. */
    public List<Repair> getRepairsReadyForCollection() throws SQLException {
        List<Repair> ready = new ArrayList<>();
        for (Repair repair : repairDAO.findAll()) {
            if (repair.getStatus() == RepairStatus.READY_FOR_COLLECTION) {
                ready.add(repair);
            }
        }
        return ready;
    }

    public List<PartAllocation> getPartsUsed(String repairId) throws SQLException {
        return allocationDAO.findByRepair(repairId);
    }

    public Optional<Invoice> findInvoice(String repairId) throws SQLException {
        return invoiceDAO.findByRepair(repairId);
    }

    public Optional<Customer> findCustomer(String customerId) throws SQLException {
        return customerDAO.findById(customerId);
    }

    public double calculateGrandTotal(double partsTotal, double serviceCharge) {
        return MoneyUtil.round(partsTotal + serviceCharge);
    }

    /**
     * Validates the payment and saves the invoice. Every rule is checked against the saved repair,
     * and the parts total is recalculated from the database rather than taken from the screen.
     */
    public Invoice payInvoice(Repair repair, String serviceChargeText, PaymentMethod method, String amountPaidText)
            throws ValidationException, SQLException {
        Validator.requireSelection(repair, "a repair");
        Repair current = repairDAO.findById(repair.getRepairId())
                .orElseThrow(() -> new ValidationException("Repair " + repair.getRepairId() + " was not found."));

        if (current.isInvoiced()) {
            throw new ValidationException("Repair " + current.getRepairId() + " has already been paid (invoice "
                    + current.getInvoiceId() + "). Duplicate payments are not allowed.");
        }
        if (current.getStatus() != RepairStatus.READY_FOR_COLLECTION) {
            throw new ValidationException("Only repairs that are Ready for Collection can be invoiced. "
                    + "Repair " + current.getRepairId() + " is " + current.getStatus() + ".");
        }

        // Use the service charge already set on the repair; otherwise it must be entered now.
        boolean chargeEnteredNow = current.getServiceCharge() == null;
        double serviceCharge = chargeEnteredNow
                ? Validator.requireNonNegativeAmount(serviceChargeText, "Service charge")
                : current.getServiceCharge();

        double partsTotal = MoneyUtil.round(allocationService.calculatePartsTotal(
                allocationDAO.findByRepair(current.getRepairId())));
        double grandTotal = calculateGrandTotal(partsTotal, serviceCharge);

        Validator.requireSelection(method, "a payment method");
        double amountPaid = MoneyUtil.round(Validator.requireNonNegativeAmount(amountPaidText, "Amount paid"));
        double change = calculateChange(method, grandTotal, amountPaid);

        Invoice invoice = new Invoice(invoiceDAO.nextId(), current.getRepairId(), partsTotal, serviceCharge,
                grandTotal, method, amountPaid, change, LocalDateTime.now().withNano(0));
        invoiceDAO.save(invoice, chargeEnteredNow);
        return invoice;
    }

    /**
     * Applies the full-payment rules and returns the change to give back.
     * Amounts are compared in whole cents to avoid floating-point rounding errors.
     */
    public double calculateChange(PaymentMethod method, double grandTotal, double amountPaid)
            throws ValidationException {
        long totalCents = MoneyUtil.toCents(grandTotal);
        long paidCents = MoneyUtil.toCents(amountPaid);
        if (method == PaymentMethod.CARD) {
            if (paidCents != totalCents) {
                throw new ValidationException("Card payments must be exactly the grand total of LKR "
                        + MoneyUtil.format(grandTotal) + ".");
            }
            return 0;
        }
        if (paidCents < totalCents) {
            throw new ValidationException("Only full payment is accepted. Amount paid is LKR "
                    + MoneyUtil.format((totalCents - paidCents) / 100.0) + " short of the grand total.");
        }
        return (paidCents - totalCents) / 100.0;
    }
}
