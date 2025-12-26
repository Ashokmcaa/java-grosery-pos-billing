package grocerybill.ui.controllers;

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
import javafx.stage.Window;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

import java.net.URL;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javafx.beans.property.SimpleObjectProperty;
/**
 * SaleController.java
 * Controller for sale.fxml (Sales / Billing screen)
 *
 * Features:
 * - Add items by barcode or name (mock catalog)
 * - Table of sale items with edit/remove actions
 * - Item-level and bill-level discount
 * - GST calculation, totals, payment handling (mock), print receipt (PrinterJob)
 * - Hold / Clear / Member discount / Open cash drawer stubs
 *
 * Replace mock productCatalog and persistence/payment with real implementations.
 */
public class SaleController implements Initializable {

    // Top / center controls
    @FXML private TextField txtInvoiceNo;
    @FXML private TextField txtSaleDate;

    @FXML private TextField txtBarcode;
    @FXML private TextField txtQty;
    @FXML private TextField txtItemDiscount;

    @FXML private Button btnAddItem;
    @FXML private Button btnSearch;
    @FXML private Button btnHold;
    @FXML private Button btnClear;
    @FXML private Label lblStatus;

    // Table and columns
    @FXML private TableView<SaleItem> tblSaleItems;
    @FXML private TableColumn<SaleItem, String> colSProduct;
    @FXML private TableColumn<SaleItem, String> colSBarcode;
    @FXML private TableColumn<SaleItem, Integer> colSQty;
    @FXML private TableColumn<SaleItem, Double> colSRate;
    @FXML private TableColumn<SaleItem, Double> colSDisc;
    @FXML private TableColumn<SaleItem, Double> colSAmount;
    @FXML private TableColumn<SaleItem, SaleItem> colSAction;

    // Payment summary
    @FXML private TextField txtSubtotal;
    @FXML private TextField txtBillDiscount;
    @FXML private TextField txtGSTPercent;
    @FXML private TextField txtGSTAmount;
    @FXML private TextField txtGrandTotal;

    @FXML private ComboBox<String> cmbPaymentMethod;
    @FXML private TextField txtPaidAmount;
    @FXML private TextField txtBalance;

    @FXML private Button btnPayPrint;
    @FXML private Button btnSaveSale;
    @FXML private Button btnCancelSale;
    @FXML private Button btnMemberDisc;
    @FXML private Button btnOpenDrawer;

    // backing data
    private final ObservableList<SaleItem> items = FXCollections.observableArrayList();
    private final Map<String, Product> productCatalog = new HashMap<>(); // mock
    private final DecimalFormat df = new DecimalFormat("#0.00");

    // default GST %
    private static final double DEFAULT_GST_PERCENT = 18.0;

    // invoice number generator (mock)
    private final Random rnd = new Random();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // init invoice/date
        txtInvoiceNo.setText(generateInvoiceNo());
        txtSaleDate.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        // product catalog (mock). Keys: barcode and lowercase name
        productCatalog.put("123456", new Product("Milk 1L", "123456", 45.0));
        productCatalog.put("987654", new Product("Bread", "987654", 30.0));
        productCatalog.put("apple", new Product("Apple (1pc)", "apple", 10.0));
        productCatalog.put("rice", new Product("Rice 5kg", "rice", 400.0));
        productCatalog.put("soap", new Product("Bath Soap", "soap", 25.0));
        // name-based (lowercase)
        productCatalog.put("milk 1l", productCatalog.get("123456"));
        productCatalog.put("bread", productCatalog.get("987654"));

        // table columns
        colSProduct.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colSBarcode.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        colSQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colSRate.setCellValueFactory(new PropertyValueFactory<>("rate"));
        colSDisc.setCellValueFactory(new PropertyValueFactory<>("discountPercent"));
        colSAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        // ====== Action column (edit/remove) ======
        // முக்கியம்: colSAction field-ஐ இந்த மாதிரி declare பண்ணுங்க:
        // @FXML private TableColumn<SaleItem, SaleItem> colSAction;
        colSAction.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue()));

        colSAction.setCellFactory(tc -> new TableCell<SaleItem, SaleItem>() {
            @Override
            protected void updateItem(SaleItem saleItem, boolean empty) {
                super.updateItem(saleItem, empty);
                if (empty || saleItem == null) {
                    setGraphic(null);
                    return;
                }
                Button btnEdit = new Button("Edit");
                Button btnRemove = new Button("Remove");
                btnEdit.setOnAction(e -> openEditDialog(saleItem));
                btnRemove.setOnAction(e -> {
                    items.remove(saleItem);
                    refreshTableAndTotals();
                });
                HBox h = new HBox(6, btnEdit, btnRemove);
                h.setPadding(new Insets(2));
                setGraphic(h);
            }
        });

        tblSaleItems.setItems(items);

        // payment method combobox
        cmbPaymentMethod.setItems(FXCollections.observableArrayList("Cash", "Card", "UPI", "Split"));
        cmbPaymentMethod.getSelectionModel().selectFirst();

        // default GST percent
        txtGSTPercent.setText(String.valueOf(DEFAULT_GST_PERCENT));

        // listeners: recalc when bill discount, GST percent or paid amount changes
        txtBillDiscount.textProperty().addListener((obs, oldV, newV) -> refreshTotalsOnly());
        txtGSTPercent.textProperty().addListener((obs, oldV, newV) -> refreshTotalsOnly());
        txtPaidAmount.textProperty().addListener((obs, oldV, newV) -> updateBalance());

        // allow adding item on Enter in barcode field
        txtBarcode.setOnKeyPressed((KeyEvent ke) -> {
            if (ke.getCode() == KeyCode.ENTER) {
                handleAddItem(null);
            }
        });

        // init totals
        refreshTableAndTotals();

        showStatus("Ready");
    }

    // ------------------- Handlers -------------------

    @FXML
    private void handleAddItem(ActionEvent event) {
        String key = Optional.ofNullable(txtBarcode.getText()).orElse("").trim();
        if (key.isEmpty()) {
            showStatus("Enter barcode or product name.");
            return;
        }
        int qty = parseIntSafe(txtQty.getText(), 1);
        double itemDiscPct = parseDoubleSafe(txtItemDiscount.getText(), 0.0);

        Product p = productCatalog.get(key.toLowerCase());
        double rate;
        if (p != null) {
            rate = p.price;
        } else {
            // try numeric barcode search fallback: if input numeric and exists
            p = productCatalog.get(key);
            if (p != null) rate = p.price;
            else {
                showStatus("Product not found in catalog: " + key);
                return;
            }
        }

        // if same product exists, increase qty and update discount/rate if provided
        for (SaleItem it : items) {
            if (it.getBarcode() != null && it.getBarcode().equalsIgnoreCase(p.barcode)) {
                it.setQuantity(it.getQuantity() + qty);
                it.setDiscountPercent(itemDiscPct); // override
                it.setRate(rate);
                tblSaleItems.refresh();
                refreshTableAndTotals();
                clearAddRow();
                return;
            }
        }

        SaleItem newItem = new SaleItem(p.name, p.barcode, qty, rate, itemDiscPct);
        items.add(newItem);
        refreshTableAndTotals();
        clearAddRow();
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        String q = Optional.ofNullable(txtBarcode.getText()).orElse("").trim().toLowerCase();
        if (q.isEmpty()) { showStatus("Enter search text"); return; }
        // simple listing of matches
        List<Product> matches = new ArrayList<>();
        for (Map.Entry<String, Product> e : productCatalog.entrySet()) {
            Product pr = e.getValue();
            if (pr.name.toLowerCase().contains(q) || pr.barcode.toLowerCase().contains(q)) {
                if (!matches.contains(pr)) matches.add(pr);
            }
        }
        if (matches.isEmpty()) {
            showStatus("No products found for: " + q);
        } else {
            StringBuilder sb = new StringBuilder("Found: ");
            for (Product pr : matches) sb.append(pr.name).append(" | ");
            showStatus(sb.toString());
        }
    }

    @FXML
    private void handleHold(ActionEvent event) {
        // TODO: implement hold logic (persist current cart to DB/cache)
        showStatus("Sale put on hold (mock).");
    }

    @FXML
    private void handleClear(ActionEvent event) {
        boolean conf = confirmDialog("Clear Sale", "Clear current sale items?");
        if (!conf) return;
        items.clear();
        refreshTableAndTotals();
        showStatus("Cleared current sale.");
    }

    @FXML
    private void handlePayAndPrint(ActionEvent event) {
        double grand = parseDoubleSafe(txtGrandTotal.getText(), 0.0);
        if (grand <= 0 || items.isEmpty()) {
            showStatus("Nothing to pay.");
            return;
        }
        double paid = parseDoubleSafe(txtPaidAmount.getText(), 0.0);
        String method = cmbPaymentMethod.getSelectionModel().getSelectedItem();

        // simple payment simulation
        if ("Cash".equalsIgnoreCase(method) && paid < grand) {
            showStatus("Insufficient cash paid.");
            return;
        }
        // For Card/UPI we'd call payment gateway — here we simulate success
        boolean paymentSuccess = true;

        if (paymentSuccess) {
            // print receipt
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job != null && job.showPrintDialog(getWindow())) {
                // Ideally print a nicely formatted Node (invoice). Here we print the TableView as example.
                boolean printed = job.printPage(tblSaleItems);
                if (printed) job.endJob();
            }
            // save sale (mock)
            saveSaleMock();
            // clear cart after successful sale
            items.clear();
            refreshTableAndTotals();
            txtInvoiceNo.setText(generateInvoiceNo());
            txtSaleDate.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            showStatus("Payment successful. Receipt printed (if printer chosen).");
        } else {
            showStatus("Payment failed.");
        }
    }

    @FXML
    private void handleSaveSale(ActionEvent event) {
        if (items.isEmpty()) {
            showStatus("Add items before saving.");
            return;
        }
        boolean saved = saveSaleMock();
        if (saved) {
            items.clear();
            refreshTableAndTotals();
            txtInvoiceNo.setText(generateInvoiceNo());
            txtSaleDate.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            showStatus("Sale saved (mock).");
        } else {
            showStatus("Save failed.");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        boolean conf = confirmDialog("Cancel Sale", "Cancel this sale?");
        if (conf) {
            items.clear();
            refreshTableAndTotals();
            showStatus("Sale cancelled.");
        }
    }

    @FXML
    private void handleMemberDiscount(ActionEvent event) {
        // apply a flat member discount of e.g., 5% on grand total
        double discPct = 5.0;
        txtBillDiscount.setText(df.format(parseDoubleSafe(txtBillDiscount.getText(), 0.0) + (calculateSubtotal() * discPct / 100.0)));
        refreshTableAndTotals();
        showStatus("Member discount of " + df.format(discPct) + "% applied (approx).");
    }

    @FXML
    private void handleOpenDrawer(ActionEvent event) {
        // Hardware interaction is hardware-specific; here we simulate.
        showStatus("Cash drawer opened (mock).");
    }

    // ------------------- Utility & Helpers -------------------

    private void refreshTableAndTotals() {
        tblSaleItems.refresh();
        refreshTotalsOnly();
    }

    private void refreshTotalsOnly() {
        double subtotal = calculateSubtotal();
        txtSubtotal.setText(df.format(subtotal));

        // bill discount - can be entered as numeric (amount) or percentage? Here we assume amount
        double billDisc = parseDoubleSafe(txtBillDiscount.getText(), 0.0);

        double gstPct = parseDoubleSafe(txtGSTPercent.getText(), DEFAULT_GST_PERCENT);
        double gstAmount = (subtotal - billDisc) * (gstPct / 100.0);
        if (gstAmount < 0) gstAmount = 0;

        txtGSTAmount.setText(df.format(gstAmount));
        double grand = subtotal - billDisc + gstAmount;
        if (grand < 0) grand = 0;
        txtGrandTotal.setText(df.format(grand));

        updateBalance();
    }

    private void updateBalance() {
        double paid = parseDoubleSafe(txtPaidAmount.getText(), 0.0);
        double grand = parseDoubleSafe(txtGrandTotal.getText(), 0.0);
        double bal = paid - grand;
        txtBalance.setText(df.format(bal));
    }

    private double calculateSubtotal() {
        double s = 0.0;
        for (SaleItem it : items) s += it.getAmount();
        return s;
    }

    private void clearAddRow() {
        txtBarcode.clear();
        txtQty.setText("1");
        txtItemDiscount.setText("0");
    }

    private boolean saveSaleMock() {
        // create a simple sale summary and print to console (replace with DB persistence)
        double subtotal = calculateSubtotal();
        double billDisc = parseDoubleSafe(txtBillDiscount.getText(), 0.0);
        double gst = parseDoubleSafe(txtGSTAmount.getText(), 0.0);
        double grand = parseDoubleSafe(txtGrandTotal.getText(), 0.0);
        System.out.println("=== Saving sale (mock) ===");
        System.out.println("Invoice: " + txtInvoiceNo.getText());
        System.out.println("Date: " + txtSaleDate.getText());
        System.out.println("Items: " + items.size());
        System.out.println("Subtotal: " + subtotal + " BillDisc: " + billDisc + " GST: " + gst + " Grand: " + grand);
        for (SaleItem it : items) {
            System.out.println(" - " + it.getProductName() + " x" + it.getQuantity() + " @ " + it.getRate() + " disc%:" + it.getDiscountPercent() + " => " + it.getAmount());
        }
        // return true as saved successfully
        return true;
    }

    private void openEditDialog(SaleItem saleItem) {
        // Simple inline edit using TextInputDialogs (or better: custom dialog)
        TextInputDialog dQty = new TextInputDialog(String.valueOf(saleItem.getQuantity()));
        dQty.setTitle("Edit Quantity");
        dQty.setHeaderText(null);
        dQty.setContentText("Quantity:");
        Optional<String> rQty = dQty.showAndWait();
        rQty.ifPresent(qs -> {
            int q = parseIntSafe(qs, saleItem.getQuantity());
            saleItem.setQuantity(q);
            // edit discount
            TextInputDialog dDisc = new TextInputDialog(String.valueOf(saleItem.getDiscountPercent()));
            dDisc.setTitle("Edit Discount %");
            dDisc.setHeaderText(null);
            dDisc.setContentText("Discount %:");
            Optional<String> rDisc = dDisc.showAndWait();
            rDisc.ifPresent(ds -> {
                double dp = parseDoubleSafe(ds, saleItem.getDiscountPercent());
                saleItem.setDiscountPercent(dp);
                tblSaleItems.refresh();
                refreshTableAndTotals();
            });
        });
    }

    private String generateInvoiceNo() {
        return "INV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + (100 + rnd.nextInt(900));
    }

    private void showStatus(String msg) {
        if (lblStatus != null) lblStatus.setText(msg);
        System.out.println("[STATUS] " + msg);
    }

    private boolean confirmDialog(String title, String content) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(content);
        Optional<ButtonType> res = a.showAndWait();
        return res.isPresent() && res.get() == ButtonType.OK;
    }

    private void showAlert(String title, String content) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(content);
        a.showAndWait();
    }

    private Window getWindow() {
        Node n = tblSaleItems;
        if (n != null && n.getScene() != null) return n.getScene().getWindow();
        return null;
    }

    private int parseIntSafe(String s, int def) {
        try { return s == null || s.trim().isEmpty() ? def : Integer.parseInt(s.trim()); }
        catch (NumberFormatException ex) { return def; }
    }

    private double parseDoubleSafe(String s, double def) {
        try { return s == null || s.trim().isEmpty() ? def : Double.parseDouble(s.trim()); }
        catch (NumberFormatException ex) { return def; }
    }

    // ------------------- Inner model classes -------------------

    public static class SaleItem {
        private String productName;
        private String barcode;
        private int quantity;
        private double rate;
        private double discountPercent; // item-level percent
        private double amount;

        public SaleItem() {}

        public SaleItem(String productName, String barcode, int quantity, double rate, double discountPercent) {
            this.productName = productName;
            this.barcode = barcode;
            this.quantity = quantity;
            this.rate = rate;
            this.discountPercent = discountPercent;
            recalcAmount();
        }

        private void recalcAmount() {
            double gross = quantity * rate;
            double disc = gross * (discountPercent / 100.0);
            this.amount = gross - disc;
            if (this.amount < 0) this.amount = 0;
        }

        // getters / setters
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public String getBarcode() { return barcode; }
        public void setBarcode(String barcode) { this.barcode = barcode; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; recalcAmount(); }

        public double getRate() { return rate; }
        public void setRate(double rate) { this.rate = rate; recalcAmount(); }

        public double getDiscountPercent() { return discountPercent; }
        public void setDiscountPercent(double discountPercent) { this.discountPercent = discountPercent; recalcAmount(); }

        public double getAmount() { return amount; }
    }

    private static class Product {
        final String name;
        final String barcode;
        final double price;
        Product(String name, String barcode, double price) { this.name = name; this.barcode = barcode; this.price = price; }
    }
}
