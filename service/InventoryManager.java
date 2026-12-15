package service;

import exception.InsufficientStockException;
import exception.InvalidInputException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import model.CatalogItem;
import model.MaterialItem;
import model.QuoteLineItem;
import model.ServiceItem;

public class InventoryManager {
    private final List<CatalogItem> catalog = new ArrayList<>();
    private final List<QuoteLineItem> currentQuote = new ArrayList<>();

    public void addItem(CatalogItem item) {
        if (item == null) {
            throw new InvalidInputException("Item cannot be null.");
        }
        if (findById(item.getId()) != null) {
            throw new InvalidInputException("Duplicate item ID: " + item.getId());
        }
        catalog.add(item);
    }

    public CatalogItem findById(String id) {
        if (id == null) return null;
        for (CatalogItem item : catalog) {
            if (item.getId().equalsIgnoreCase(id.trim())) {
                return item;
            }
        }
        return null;
    }

    public List<CatalogItem> getAllItems() {
        return new ArrayList<>(catalog);
    }

    public void restockItem(String id, int addQty) {
        if (addQty <= 0) {
            throw new InvalidInputException("Restock quantity must be positive.");
        }
        CatalogItem item = findById(id);
        if (item == null) {
            throw new InvalidInputException("Item not found with ID: " + id);
        }
        if (item instanceof ServiceItem) {
            throw new InvalidInputException("Service items do not use physical stock.");
        }
        item.setStockQuantity(item.getStockQuantity() + addQty);
    }

    public void addToQuote(String id, int quantity) throws InsufficientStockException {
        CatalogItem item = findById(id);
        if (item == null) {
            throw new InvalidInputException("Item not found with ID: " + id);
        }
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero.");
        }
        if (item instanceof MaterialItem && quantity > item.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for " + item.getName() +
                    " (Available: " + item.getStockQuantity() + ", Requested: " + quantity + ")");
        }

        QuoteLineItem line = new QuoteLineItem(item, quantity);
        currentQuote.add(line);

        if (item instanceof MaterialItem) {
            item.setStockQuantity(item.getStockQuantity() - quantity);
        }
    }

    public double getQuoteTotal() {
        double total = 0.0;
        for (QuoteLineItem line : currentQuote) {
            total += line.getLineTotal();
        }
        return total;
    }

    public void printQuote() {
        if (currentQuote.isEmpty()) {
            System.out.println("Current quotation is empty.");
            return;
        }
        System.out.println("\n--- CURRENT QUOTATION ---");
        for (QuoteLineItem line : currentQuote) {
            System.out.println(line);
        }
        System.out.printf("Grand Total: ₹%.2f%n", getQuoteTotal());
        System.out.println("-------------------------");
    }

    public void exportQuoteToCsv(String fileName) throws IOException {
        if (currentQuote.isEmpty()) {
            throw new InvalidInputException("Cannot export an empty quotation.");
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println("ItemID,ItemName,Type,Category,Quantity,LineTotal");
            for (QuoteLineItem line : currentQuote) {
                CatalogItem it = line.getItem();
                pw.printf("%s,\"%s\",%s,\"%s\",%d,%.2f%n",
                        it.getId(), it.getName(), it.getItemType(), it.getCategory(),
                        line.getQuantity(), line.getLineTotal());
            }
            pw.printf("TOTAL,,,,,%.2f%n", getQuoteTotal());
        }
    }

    public void clearQuote() {
        currentQuote.clear();
    }
}