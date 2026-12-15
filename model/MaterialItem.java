package model;

import exception.InvalidInputException;

public class MaterialItem extends CatalogItem {
    private final double bulkDiscountRate; // e.g., 0.05 for 5% off on qty >= 10

    public MaterialItem(String id, String name, String category, double unitPrice, int stockQuantity, double bulkDiscountRate) {
        super(id, name, category, unitPrice, stockQuantity);
        if (bulkDiscountRate < 0 || bulkDiscountRate > 0.5) {
            throw new InvalidInputException("Bulk discount rate must be between 0.0 and 0.5.");
        }
        this.bulkDiscountRate = bulkDiscountRate;
    }

    public double getBulkDiscountRate() {
        return bulkDiscountRate;
    }

    @Override
    public String getItemType() {
        return "MATERIAL";
    }

    @Override
    public double calculateLineTotal(int quantity) {
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero.");
        }
        double subtotal = getUnitPrice() * quantity;
        if (quantity >= 10) {
            subtotal = subtotal * (1.0 - bulkDiscountRate);
        }
        return subtotal;
    }
}