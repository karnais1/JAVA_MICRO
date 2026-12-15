package model;

import exception.InvalidInputException;

public abstract class CatalogItem {
    private final String id;
    private String name;
    private String category;
    private double unitPrice;
    private int stockQuantity;

    public CatalogItem(String id, String name, String category, double unitPrice, int stockQuantity) {
        if (id == null || id.isBlank()) {
            throw new InvalidInputException("Item ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Item name cannot be empty.");
        }
        if (category == null || category.isBlank()) {
            throw new InvalidInputException("Category cannot be empty.");
        }
        if (unitPrice < 0) {
            throw new InvalidInputException("Unit price cannot be negative.");
        }
        if (stockQuantity < 0) {
            throw new InvalidInputException("Stock quantity cannot be negative.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.category = category.trim();
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Item name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new InvalidInputException("Category cannot be empty.");
        }
        this.category = category.trim();
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0) {
            throw new InvalidInputException("Unit price cannot be negative.");
        }
        this.unitPrice = unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new InvalidInputException("Stock quantity cannot be negative.");
        }
        this.stockQuantity = stockQuantity;
    }

    public abstract String getItemType();

    public abstract double calculateLineTotal(int quantity);

    @Override
    public String toString() {
        return String.format("[%s] %-24s | Type: %-8s | Cat: %-14s | Price: ₹%.2f | Stock: %d",
                id, name, getItemType(), category, unitPrice, stockQuantity);
    }
}