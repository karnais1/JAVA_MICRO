package model;

import exception.InvalidInputException;

public class ServiceItem extends CatalogItem {
    private final double taxRate; // e.g., 0.18 for 18% GST

    public ServiceItem(String id, String name, String category, double unitPrice, double taxRate) {
        // Services use a high virtual availability count (999999) for non-stock billing
        super(id, name, category, unitPrice, 999999);
        if (taxRate < 0 || taxRate > 0.5) {
            throw new InvalidInputException("Tax rate must be between 0.0 and 0.5.");
        }
        this.taxRate = taxRate;
    }

    public double getTaxRate() {
        return taxRate;
    }

    @Override
    public String getItemType() {
        return "SERVICE";
    }

    @Override
    public double calculateLineTotal(int quantity) {
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero.");
        }
        double baseAmount = getUnitPrice() * quantity;
        return baseAmount * (1.0 + taxRate);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-24s | Type: %-8s | Cat: %-14s | Rate: ₹%.2f (Tax %.0f%%)",
                getId(), getName(), getItemType(), getCategory(), getUnitPrice(), taxRate * 100);
    }
}