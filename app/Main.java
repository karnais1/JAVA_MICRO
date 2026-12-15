package app;

import exception.InsufficientStockException;
import exception.InvalidInputException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import model.CatalogItem;
import model.MaterialItem;
import model.ServiceItem;
import service.InventoryManager;

public class Main {
    public static void main(String[] args) {
        InventoryManager manager = new InventoryManager();
        seedSampleData(manager);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> displayCatalog(manager.getAllItems());
                    case "2" -> addMaterialPrompt(scanner, manager);
                    case "3" -> addServicePrompt(scanner, manager);
                    case "4" -> restockPrompt(scanner, manager);
                    case "5" -> addToQuotePrompt(scanner, manager);
                    case "6" -> manager.printQuote();
                    case "7" -> {
                        manager.exportQuoteToCsv("quotes_export.csv");
                        System.out.println("Exported quotation to quotes_export.csv");
                    }
                    case "8" -> {
                        manager.clearQuote();
                        System.out.println("Current quotation cleared.");
                    }
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting application.");
                    }
                    default -> System.out.println("Invalid choice. Please select 0-8.");
                }
            } catch (InvalidInputException | InsufficientStockException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File export error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid numeric value.");
            }
        }
        scanner.close();
    }

    private static void seedSampleData(InventoryManager manager) {
        manager.addItem(new MaterialItem("MAT-101", "Standard Cement Bag", "Building", 420.0, 50, 0.05));
        manager.addItem(new MaterialItem("MAT-102", "PVC Conduit Pipe", "Electrical", 180.0, 30, 0.08));
        manager.addItem(new ServiceItem("SRV-201", "Site Inspection & Layout", "Consulting", 1500.0, 0.18));
    }

    private static void printMenu() {
        System.out.println("\n=== MODULAR INVENTORY & QUOTATION SYSTEM ===");
        System.out.println("1. View Catalog");
        System.out.println("2. Add Material Item");
        System.out.println("3. Add Service Item");
        System.out.println("4. Restock Material Item");
        System.out.println("5. Add Item to Quotation");
        System.out.println("6. View Current Quotation");
        System.out.println("7. Export Quotation to CSV");
        System.out.println("8. Clear Current Quotation");
        System.out.println("0. Exit");
    }

    private static void displayCatalog(List<CatalogItem> items) {
        System.out.println("\n--- CATALOG ---");
        if (items.isEmpty()) {
            System.out.println("No items in catalog.");
            return;
        }
        for (CatalogItem item : items) {
            System.out.println(item);
        }
    }

    private static void addMaterialPrompt(Scanner sc, InventoryManager manager) {
        System.out.print("Item ID (e.g., MAT-103): ");
        String id = sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Category: ");
        String cat = sc.nextLine();
        System.out.print("Unit Price (₹): ");
        double price = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Initial Stock Qty: ");
        int stock = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Bulk Discount Rate (e.g., 0.05 for 5%): ");
        double disc = Double.parseDouble(sc.nextLine().trim());

        manager.addItem(new MaterialItem(id, name, cat, price, stock, disc));
        System.out.println("Material item added successfully.");
    }

    private static void addServicePrompt(Scanner sc, InventoryManager manager) {
        System.out.print("Service ID (e.g., SRV-202): ");
        String id = sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Category: ");
        String cat = sc.nextLine();
        System.out.print("Base Rate (₹): ");
        double rate = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Tax Rate (e.g., 0.18 for 18%): ");
        double tax = Double.parseDouble(sc.nextLine().trim());

        manager.addItem(new ServiceItem(id, name, cat, rate, tax));
        System.out.println("Service item added successfully.");
    }

    private static void restockPrompt(Scanner sc, InventoryManager manager) {
        System.out.print("Material ID: ");
        String id = sc.nextLine();
        System.out.print("Quantity to add: ");
        int qty = Integer.parseInt(sc.nextLine().trim());
        manager.restockItem(id, qty);
        System.out.println("Stock updated successfully.");
    }

    private static void addToQuotePrompt(Scanner sc, InventoryManager manager) throws InsufficientStockException {
        System.out.print("Item ID: ");
        String id = sc.nextLine();
        System.out.print("Quantity: ");
        int qty = Integer.parseInt(sc.nextLine().trim());
        manager.addToQuote(id, qty);
        System.out.println("Added to quotation.");
    }
}