package com.retech.retech.service;

import com.retech.retech.dao.SparePartDAO;
import com.retech.retech.model.SparePart;
import com.retech.retech.util.Validator;

import java.sql.SQLException;
import java.util.List;

/**
 * Business rules for spare parts: validation, ID generation, restocking and safe deletion.
 * Numeric fields arrive as text from the form and are parsed and validated here.
 */
public class SparePartService {

    private final SparePartDAO sparePartDAO = new SparePartDAO();

    public List<SparePart> getAllParts() throws SQLException {
        return sparePartDAO.findAll();
    }

    public SparePart addPart(String partName, String category, String compatibleDevice,
                             String unitPrice, String stockQuantity, String reorderLevel)
            throws ValidationException, SQLException {
        SparePart part = new SparePart(
                sparePartDAO.nextId(),
                Validator.requireText(partName, "Part name"),
                Validator.requireText(category, "Category"),
                Validator.requireText(compatibleDevice, "Compatible device"),
                Validator.requireNonNegativeAmount(unitPrice, "Unit price"),
                Validator.requireNonNegativeInt(stockQuantity, "Stock quantity"),
                Validator.requireNonNegativeInt(reorderLevel, "Reorder level"));
        sparePartDAO.insert(part);
        return part;
    }

    /** Stock quantity is kept as-is; use restock to add stock. */
    public void updatePart(SparePart existing, String partName, String category, String compatibleDevice,
                           String unitPrice, String reorderLevel) throws ValidationException, SQLException {
        SparePart part = new SparePart(
                existing.getPartId(),
                Validator.requireText(partName, "Part name"),
                Validator.requireText(category, "Category"),
                Validator.requireText(compatibleDevice, "Compatible device"),
                Validator.requireNonNegativeAmount(unitPrice, "Unit price"),
                existing.getStockQuantity(),
                Validator.requireNonNegativeInt(reorderLevel, "Reorder level"));
        sparePartDAO.update(part);
    }

    /** @return the quantity that was added */
    public int restock(String partId, String quantity) throws ValidationException, SQLException {
        int amount = Validator.requirePositiveInt(quantity, "Restock quantity");
        sparePartDAO.restock(partId, amount);
        return amount;
    }

    /** Parts that have been used in a repair cannot be deleted, to keep repair history intact. */
    public void deletePart(String partId) throws ValidationException, SQLException {
        if (sparePartDAO.isUsedInRepairs(partId)) {
            throw new ValidationException("Part " + partId
                    + " has been used in repairs and cannot be deleted. Restock it instead of recreating it.");
        }
        sparePartDAO.delete(partId);
    }
}
