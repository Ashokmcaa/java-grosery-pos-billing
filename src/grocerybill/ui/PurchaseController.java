package grocerybill.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.scene.layout.Region;
import javafx.stage.Window;

import java.net.URL;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.*;

import javafx.beans.property.SimpleObjectProperty;

/**
 * PurchaseController.java
 *
 * Controller for purchase.fxml
 * - Add / Remove purchase items
 * - Maintain totals (subtotal, GST, grand total)
 * - Save purchase (mock) and print (basic PrinterJob example)
 *
 * Replace mock productCatalog and savePurchase(...) with real DB/DAO calls as needed.
 */
public class PurchaseController implements Initializable {

    // --- FXML injected controls (match purchase.fxml) ---
    @FXML private TextField txtSupplier;
    @FXML private TextField txtInvoiceNo;
    @FXML private DatePicker dtpPurchaseDate;
    @FXML private TextField txtBarcodeOrName;
    @FXML private TextField txtItemQty;
    @FXML private TextField txtItemRate;
    @FXML private Button btnAddItem;
    @FXML private TableView<PurchaseItem> tblPurchaseItems;
    @FXML private TableColumn<PurchaseItem, String> colPName;
    @FXML private TableColumn<PurchaseItem, Integer> colPQty;
    @FXML private TableColumn<PurchaseItem, String> colPUnit;
    @FXML private TableColumn<PurchaseItem, Double> colPPrice;
    @FXML private TableColumn<PurchaseItem, Double> colPAmount;
    @FXML private TableColumn<PurchaseItem, PurchaseItem> colPAction;
    @FXML private TextField txtTotalAmount;
    @FXML private TextArea txtRemarks;
    @FXML private Button btnSave;
    @FXML private Button btnPrint;
    @FXML private Button btnCancel;

    // Right side summary
    @FXML private Label lblItemsCount;
    @FXML private Label lblSubtotal;
    @FXML private Label lblGST;
    @FXML private Label lblGrandTotal;
    @FXML private TextArea txtSupplierDetails;

    // backing data
    private final ObservableList<PurchaseItem> items = FXCollections.observableArrayList();
    private final DecimalFormat df = new DecimalFormat("#0.00");
    private final Map<String, Product> productCatalog = new HashMap<>(); // mock lookup

    // GST percent used for purchase (example)
    private static final double GST_PERCENT = 18.0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // default date
        dtpPurchaseDate.setValue(LocalDate.now());

        // setup productCatalog (mock). Replace with DB lookup as needed.
        productCatalog.put("123456", new Product("Milk 1L", "Litre", 35.0));
        productCatalog.put("987654", new Product("Bread", "Piece", 20.0));
        productCatalog.put("rice", new Product("Rice 5kg", "Kg", 380.0));
        productCatalog.put("soap", new Product("Bath Soap", "Piece", 25.0));
        // also allow name-based lookup (lowercase keys)
        productCatalog.put("milk 1l", productCatalog.get("123456"));
        productCatalog.put("bread", productCatalog.get("987654"));

        // Table columns
        colPName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colPQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colPUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colPPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colPAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        // Action column: Remove button
        // முக்கியம்: colPAction declaration-ஐ TableColumn<PurchaseItem, PurchaseItem> என்று இருக்க வைக்கவும்
        colPAction.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue()));

        colPAction.setCellFactory(tc -> new TableCell<PurchaseItem, PurchaseItem>() {
            @Override
            protected void updateItem(PurchaseItem p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) {
                    setGraphic(null);
                    return;
                }
                Button btnRemove = new Button("Remove");
                btnRemove.setOnAction(e -> {
                    items.remove(p);
                    recalcTotals();
                });
                HBox h = new HBox(6, btnRemove);
                h.setPadding(new Insets(2));
                setGraphic(h);
            }
        });

        tblPurchaseItems.setItems(items);

        // init totals
        recalcTotals();
    }

    // ===== FXML handlers =====

    /**
     * Add item to purchase list. If product already in list (same name), increase qty.
     */
    @FXML
    private void handleAddItem(ActionEvent event) {
        String key = Optional.ofNullable(txtBarcodeOrName.getText()).orElse("").trim();
        if (key.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Input required", "Enter barcode or product name.");
            return;
        }

        int qty = parseIntSafe(txtItemQty.getText(), 1);
        double rate = parseDoubleSafe(txtItemRate.getText(), -1.0);

        // Lookup product in catalog
        Product p = productCatalog.get(key.toLowerCase());
        if (p == null) {
            // If not found, allow adding ad-hoc product with provided info (require rate)
            if (rate < 0) {
                showAlert(Alert.AlertType.WARNING, "Product not found", "Product not found in catalog. Please provide unit price to add ad-hoc product.");
                return;
            }
            p = new Product(key, "Piece", rate);
        } else {
            // If product found and rate not provided, use product default purchase price
            if (rate < 0) {
                rate = p.price;
            }
        }

        // If same product name exists in table, just increase quantity
        for (PurchaseItem it : items) {
            if (it.getProductName().equalsIgnoreCase(p.name)) {
                it.setQuantity(it.getQuantity() + qty);
                it.setUnitPrice(rate); // update unit price if user specified
                tblPurchaseItems.refresh();
                recalcTotals();
                clearAddRow();
                return;
            }
        }

        // else add new
        PurchaseItem newItem = new PurchaseItem(p.name, qty, p.unit, rate);
        items.add(newItem);
        recalcTotals();
        clearAddRow();
    }

    @FXML
    private void handleRemoveItem(ActionEvent event) {
        PurchaseItem sel = tblPurchaseItems.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert(Alert.AlertType.INFORMATION, "No selection", "Select an item to remove.");
            return;
        }
        items.remove(sel);
        recalcTotals();
    }

    @FXML
    private void handleSavePurchase(ActionEvent event) {
        // basic validation
        String supplier = Optional.ofNullable(txtSupplier.getText()).orElse("").trim();
        if (supplier.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Supplier is required.");
            return;
        }
        if (items.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Add at least one purchase item.");
            return;
        }

        // collect purchase data
        Purchase purchase = new Purchase();
        purchase.setInvoiceNo(Optional.ofNullable(txtInvoiceNo.getText()).orElse("").trim());
        purchase.setSupplier(supplier);
        purchase.setPurchaseDate(dtpPurchaseDate.getValue());
        purchase.setRemarks(Optional.ofNullable(txtRemarks.getText()).orElse("").trim());
        purchase.setItems(new ArrayList<>(items));
        purchase.setSubtotal(calculateSubtotal());
        purchase.setGst(calculateGST(purchase.getSubtotal()));
        purchase.setGrandTotal(purchase.getSubtotal() + purchase.getGst());

        // Persist purchase - currently mock
        boolean saved = savePurchase(purchase);
        if (saved) {
            showAlert(Alert.AlertType.INFORMATION, "Saved", "Purchase saved successfully.");
            // clear form after save
            clearAll();
        } else {
            showAlert(Alert.AlertType.ERROR, "Save failed", "Unable to save purchase. See logs.");
        }
    }

    @FXML
    private void handlePrint(ActionEvent event) {
        if (items.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Nothing to print", "Add items before printing.");
            return;
        }
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            showAlert(Alert.AlertType.ERROR, "Print", "No available printers.");
            return;
        }
        Window window = btnPrint.getScene().getWindow();
        boolean proceed = job.showPrintDialog(window);
        if (!proceed) {
            job.cancelJob();
            return;
        }
        // For simplicity print the TableView node; ideally compose a receipt Node
        boolean printed = job.printPage(tblPurchaseItems);
        if (printed) job.endJob();
        else showAlert(Alert.AlertType.ERROR, "Print failed", "Unable to print table.");
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        boolean confirmed = confirmDialog("Cancel", "Discard current purchase and clear form?");
        if (confirmed) clearAll();
    }

    // ===== Helpers =====

    private void recalcTotals() {
        double subtotal = calculateSubtotal();
        double gst = calculateGST(subtotal);
        double grand = subtotal + gst;

        txtTotalAmount.setText(df.format(grand));
        lblItemsCount.setText(String.valueOf(items.size()));
        lblSubtotal.setText(df.format(subtotal));
        lblGST.setText(df.format(gst));
        lblGrandTotal.setText(df.format(grand));
    }

    private double calculateSubtotal() {
        double s = 0.0;
        for (PurchaseItem it : items) s += it.getAmount();
        return s;
    }

    private double calculateGST(double subtotal) {
        return subtotal * (GST_PERCENT / 100.0);
    }

    private void clearAddRow() {
        txtBarcodeOrName.clear();
        txtItemQty.setText("1");
        txtItemRate.clear();
    }

    private void clearAll() {
        txtSupplier.clear();
        txtInvoiceNo.clear();
        dtpPurchaseDate.setValue(LocalDate.now());
        items.clear();
        txtRemarks.clear();
        txtSupplierDetails.clear();
        recalcTotals();
    }

    private boolean savePurchase(Purchase purchase) {
        // TODO: replace with real DB/DAO persistence (JDBC/ORM). For now it's a mock that returns true.
        System.out.println("=== Saving purchase (mock) ===");
        System.out.println("Invoice: " + purchase.getInvoiceNo());
        System.out.println("Supplier: " + purchase.getSupplier());
        System.out.println("Date: " + purchase.getPurchaseDate());
        System.out.println("Items: " + purchase.getItems().size());
        System.out.println("Subtotal: " + purchase.getSubtotal());
        System.out.println("GST: " + purchase.getGst());
        System.out.println("GrandTotal: " + purchase.getGrandTotal());
        // you can write to DB here
        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    private boolean confirmDialog(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        Optional<ButtonType> res = a.showAndWait();
        return res.isPresent() && res.get() == ButtonType.OK;
    }

    private int parseIntSafe(String s, int def) {
        try { return s == null || s.trim().isEmpty() ? def : Integer.parseInt(s.trim()); }
        catch (NumberFormatException ex) { return def; }
    }

    private double parseDoubleSafe(String s, double def) {
        try { return s == null || s.trim().isEmpty() ? def : Double.parseDouble(s.trim()); }
        catch (NumberFormatException ex) { return def; }
    }

    private Window getWindow() {
        if (btnAddItem != null && btnAddItem.getScene() != null) return btnAddItem.getScene().getWindow();
        if (btnSave != null && btnSave.getScene() != null) return btnSave.getScene().getWindow();
        return null;
    }

    // ===== Inner model classes =====

    /**
     * PurchaseItem - represents a single item in purchase table
     */
    public static class PurchaseItem {
        private String productName;
        private int quantity;
        private String unit;
        private double unitPrice;
        private double amount;

        public PurchaseItem() {}

        public PurchaseItem(String productName, int quantity, String unit, double unitPrice) {
            this.productName = productName;
            this.quantity = quantity;
            this.unit = unit;
            this.unitPrice = unitPrice;
            recalcAmount();
        }

        private void recalcAmount() {
            this.amount = this.quantity * this.unitPrice;
        }

        // getters / setters
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; recalcAmount(); }

        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }

        public double getUnitPrice() { return unitPrice; }
        public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; recalcAmount(); }

        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }
    }

    /**
     * Product - simple product representation for lookup
     */
    private static class Product {
        final String name;
        final String unit;
        final double price; // default purchase price
        Product(String name, String unit, double price) { this.name = name; this.unit = unit; this.price = price; }
    }

    /**
     * Purchase - simple container to pass purchase data for saving
     */
    private static class Purchase {
        private String invoiceNo;
        private String supplier;
        private LocalDate purchaseDate;
        private String remarks;
        private List<PurchaseItem> items;
        private double subtotal;
        private double gst;
        private double grandTotal;

        // getters/setters
        public String getInvoiceNo() { return invoiceNo; }
        public void setInvoiceNo(String invoiceNo) { this.invoiceNo = invoiceNo; }
        public String getSupplier() { return supplier; }
        public void setSupplier(String supplier) { this.supplier = supplier; }
        public LocalDate getPurchaseDate() { return purchaseDate; }
        public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
        public List<PurchaseItem> getItems() { return items; }
        public void setItems(List<PurchaseItem> items) { this.items = items; }
        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
        public double getGst() { return gst; }
        public void setGst(double gst) { this.gst = gst; }
        public double getGrandTotal() { return grandTotal; }
        public void setGrandTotal(double grandTotal) { this.grandTotal = grandTotal; }
    }
}
