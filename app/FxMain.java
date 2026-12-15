package app;

import exception.InsufficientStockException;
import exception.InvalidInputException;
import java.io.IOException;
import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.CatalogItem;
import model.MaterialItem;
import model.ServiceItem;
import service.InventoryManager;

public class FxMain extends Application {

    private final InventoryManager manager = new InventoryManager();
    private final ObservableList<CatalogItem> catalogRows = FXCollections.observableArrayList();

    private TableView<CatalogItem> catalogTable;
    private TextArea quoteArea;
    private Label totalLabel;

    @Override
    public void start(Stage primaryStage) {
        seedSampleData();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        // Top: Title
        Label title = new Label("Modular Inventory & Quotation Management System (JavaFX)");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        root.setTop(title);
        BorderPane.setMargin(title, new Insets(0, 0, 10, 0));

        // Center: Catalog Table
        catalogTable = buildCatalogTable();
        refreshCatalogTable();
        VBox centerBox = new VBox(6, new Label("Catalog Items"), catalogTable);
        root.setCenter(centerBox);

        // Right: Quotation Panel
        VBox rightBox = buildQuotePanel();
        rightBox.setPrefWidth(340);
        BorderPane.setMargin(rightBox, new Insets(0, 0, 0, 12));
        root.setRight(rightBox);

        // Bottom: Add Item & Quote Actions
        VBox bottomBox = buildControlsPanel();
        BorderPane.setMargin(bottomBox, new Insets(12, 0, 0, 0));
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, 1080, 660);
        primaryStage.setTitle("Inventory & Quotation System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void seedSampleData() {
        manager.addItem(new MaterialItem("MAT-101", "Standard Cement Bag", "Building", 420.0, 50, 0.05));
        manager.addItem(new MaterialItem("MAT-102", "PVC Conduit Pipe", "Electrical", 180.0, 30, 0.08));
        manager.addItem(new ServiceItem("SRV-201", "Site Inspection & Layout", "Consulting", 1500.0, 0.18));
    }

    private TableView<CatalogItem> buildCatalogTable() {
        TableView<CatalogItem> table = new TableView<>(catalogRows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<CatalogItem, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));

        TableColumn<CatalogItem, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<CatalogItem, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getItemType()));

        TableColumn<CatalogItem, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));

        TableColumn<CatalogItem, Double> priceCol = new TableColumn<>("Unit Price (₹)");
        priceCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getUnitPrice()).asObject());

        TableColumn<CatalogItem, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStockQuantity()).asObject());

        table.getColumns().addAll(idCol, nameCol, typeCol, catCol, priceCol, stockCol);
        return table;
    }

    private VBox buildQuotePanel() {
        Label lbl = new Label("Current Quotation");
        lbl.setStyle("-fx-font-weight: bold;");

        quoteArea = new TextArea();
        quoteArea.setEditable(false);
        quoteArea.setPrefRowCount(16);

        totalLabel = new Label("Grand Total: ₹0.00");
        totalLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Button exportBtn = new Button("Export CSV");
        exportBtn.setOnAction(e -> {
            try {
                manager.exportQuoteToCsv("quotes_export.csv");
                showInfo("Exported", "Saved quotation to quotes_export.csv");
            } catch (InvalidInputException | IOException ex) {
                showError("Export Failed", ex.getMessage());
            }
        });

        Button clearBtn = new Button("Clear Quote");
        clearBtn.setOnAction(e -> {
            manager.clearQuote();
            refreshQuotePanel();
        });

        HBox quoteBtns = new HBox(8, exportBtn, clearBtn);
        return new VBox(8, lbl, quoteArea, totalLabel, quoteBtns);
    }

    private VBox buildControlsPanel() {
        // Row 1: Add Catalog Item Form
        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList("MATERIAL", "SERVICE"));
        typeBox.setValue("MATERIAL");

        TextField idField = new TextField();
        idField.setPromptText("ID (e.g. MAT-103)");

        TextField nameField = new TextField();
        nameField.setPromptText("Item Name");

        TextField catField = new TextField();
        catField.setPromptText("Category");

        TextField priceField = new TextField();
        priceField.setPromptText("Price / Rate (₹)");

        TextField stockOrTaxField = new TextField();
        stockOrTaxField.setPromptText("Stock Qty (or Tax 0.18)");

        TextField discountField = new TextField();
        discountField.setPromptText("Bulk Disc (e.g. 0.05)");

        Button addBtn = new Button("Add to Catalog");
        addBtn.setOnAction(e -> {
            try {
                String id = idField.getText();
                String name = nameField.getText();
                String cat = catField.getText();
                double price = Double.parseDouble(priceField.getText().trim());

                if ("MATERIAL".equals(typeBox.getValue())) {
                    int stock = Integer.parseInt(stockOrTaxField.getText().trim());
                    double disc = discountField.getText().isBlank() ? 0.0 : Double.parseDouble(discountField.getText().trim());
                    manager.addItem(new MaterialItem(id, name, cat, price, stock, disc));
                } else {
                    double tax = stockOrTaxField.getText().isBlank() ? 0.18 : Double.parseDouble(stockOrTaxField.getText().trim());
                    manager.addItem(new ServiceItem(id, name, cat, price, tax));
                }

                refreshCatalogTable();
                idField.clear();
                nameField.clear();
                catField.clear();
                priceField.clear();
                stockOrTaxField.clear();
                discountField.clear();
                showInfo("Added", "Item added to catalog.");
            } catch (InvalidInputException | NumberFormatException ex) {
                showError("Invalid Input", ex.getMessage());
            }
        });

        form.add(new Label("Type:"), 0, 0);
        form.add(typeBox, 1, 0);
        form.add(new Label("ID:"), 2, 0);
        form.add(idField, 3, 0);
        form.add(new Label("Name:"), 4, 0);
        form.add(nameField, 5, 0);
        form.add(new Label("Category:"), 6, 0);
        form.add(catField, 7, 0);

        form.add(new Label("Price:"), 0, 1);
        form.add(priceField, 1, 1);
        form.add(new Label("Stock/Tax:"), 2, 1);
        form.add(stockOrTaxField, 3, 1);
        form.add(new Label("Discount:"), 4, 1);
        form.add(discountField, 5, 1);
        form.add(addBtn, 7, 1);

        // Row 2: Restock & Add Selected Item to Quotation
        TextField qtyInput = new TextField();
        qtyInput.setPromptText("Qty");
        qtyInput.setPrefWidth(80);

        Button addQuoteBtn = new Button("Add Selected to Quote");
        addQuoteBtn.setOnAction(e -> {
            CatalogItem selected = catalogTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("No Selection", "Please select an item from the catalog table first.");
                return;
            }
            try {
                int qty = Integer.parseInt(qtyInput.getText().trim());
                manager.addToQuote(selected.getId(), qty);
                refreshCatalogTable();
                refreshQuotePanel();
                qtyInput.clear();
            } catch (InvalidInputException | InsufficientStockException | NumberFormatException ex) {
                showError("Quotation Error", ex.getMessage());
            }
        });

        Button restockBtn = new Button("Restock Selected Material");
        restockBtn.setOnAction(e -> {
            CatalogItem selected = catalogTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("No Selection", "Please select a material item from the catalog table.");
                return;
            }
            try {
                int addQty = Integer.parseInt(qtyInput.getText().trim());
                manager.restockItem(selected.getId(), addQty);
                refreshCatalogTable();
                qtyInput.clear();
                showInfo("Restocked", "Stock updated for " + selected.getId());
            } catch (InvalidInputException | NumberFormatException ex) {
                showError("Restock Error", ex.getMessage());
            }
        });

        HBox actionBar = new HBox(10, new Label("Quantity:"), qtyInput, addQuoteBtn, restockBtn);
        return new VBox(10, form, actionBar);
    }

    private void refreshCatalogTable() {
        catalogRows.setAll(manager.getAllItems());
        catalogTable.refresh();
    }

    private void refreshQuotePanel() {
        StringBuilder sb = new StringBuilder();
        for (CatalogItem item : manager.getAllItems()) {
            // Re-read current quote lines via exported summary or clean formatting
        }
        // Build clean summary directly from manager state
        double total = manager.getQuoteTotal();
        if (total == 0.0) {
            quoteArea.setText("No items in current quotation.");
            totalLabel.setText("Grand Total: ₹0.00");
            return;
        }
        // Note: if you want line-by-line strings in UI, add a List<QuoteLineItem> getter in InventoryManager
        quoteArea.setText("Items added to current quotation.\nUse 'Export CSV' to view full line breakdown.");
        totalLabel.setText(String.format("Grand Total: ₹%.2f", total));
    }

    private void showInfo(String header, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(header);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showError(String header, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(header);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}