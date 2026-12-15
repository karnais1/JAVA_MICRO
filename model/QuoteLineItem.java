package model;

import exception.InvalidInputException;

public class QuoteLineItem {
    private final CatalogItem item;
    private final int quantity;
    private final double lineTotal;

    public QuoteLineItem(CatalogItem item, int quantity) {
        if (item == null) {
            throw new InvalidInputException("Catalog item cannot be null.");
        }
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero.");
        }
        this.item = item;
        this.quantity = quantity;
        this.lineTotal = item.calculateLineTotal(quantity);
    }

    public CatalogItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getLineTotal() {
        return lineTotal;
    }

    @Override
    public String toString() {
        return String.format("  - %s (%s) x %d = ₹%.2f",
                item.getName(), item.getId(), quantity, lineTotal);
    }
}