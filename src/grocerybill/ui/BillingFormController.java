package grocerybill.ui;

import grocerybill.models.Product;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class BillingFormController {

    @FXML
    private TextField txtBarcode;

    @FXML
    private Button btnAddItem;

    @FXML
    private TableView<Product> tblItems;

    @FXML
    private TableColumn<Product, String> colProduct;

    @FXML
    private TableColumn<Product, Double> colPrice;

    @FXML
    private TableColumn<Product, Integer> colQty;

    @FXML
    private TableColumn<Product, Double> colAmount;

    @FXML
    private TextField txtSubtotal;

    @FXML
    private TextField txtGST;

    @FXML
    private TextField txtGrandTotal;

    @FXML
    private Button btnPay;

    // Sample products list
    private ObservableList<Product> availableProducts = FXCollections.observableArrayList();

    // Products added to the bill
    private ObservableList<Product> billItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Sample products - using correct constructor
        availableProducts.add(new Product("Milk", "MILK001", "123456", "Ltr", "0401", 
            60.0, 45.0, 55.0, 18.0, false, 10, 100));
        availableProducts.add(new Product("Bread", "BRD001", "123457", "Pcs", "1905", 
            40.0, 25.0, 35.0, 12.0, false, 20, 50));
        availableProducts.add(new Product("Eggs", "EGG001", "123458", "Pcs", "0407", 
            8.0, 5.0, 7.0, 0.0, false, 50, 200));

        // TableView columns - using correct property names
        colProduct.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("salePrice")); // Changed from "price"
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colAmount.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getAmount()).asObject());

        // Bind TableView
        tblItems.setItems(billItems);

        // Button actions
        btnAddItem.setOnAction(e -> handleAddItem());
        btnPay.setOnAction(e -> handlePay());
    }

    // Handle adding item to bill
    private void handleAddItem() {
        String code = txtBarcode.getText().trim();
        if(code.isEmpty()) return;

        // Search by barcode or name
        Product selected = availableProducts.stream()
                .filter(p -> p.getBarcode().equals(code) || p.getName().equalsIgnoreCase(code))
                .findFirst()
                .orElse(null);

        if(selected == null) {
            showAlert("Item not found!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Add Item");
        dialog.setHeaderText("Enter quantity for " + selected.getName() + " (" + selected.getUnit() + ")");
        dialog.setContentText("Quantity:");
        dialog.showAndWait().ifPresent(qtyStr -> {
            try {
                double qty = Double.parseDouble(qtyStr); // Changed to double for decimal quantities
                if(qty > selected.getQuantity()) {
                    showAlert("Insufficient stock! Available: " + selected.getQuantity());
                    return;
                }
                
                // Check if item already exists in bill
                Product existingItem = billItems.stream()
                    .filter(p -> p.getBarcode().equals(selected.getBarcode()))
                    .findFirst()
                    .orElse(null);

                if (existingItem != null) {
                    // Update quantity if item already exists
                    existingItem.setQuantity(existingItem.getQuantity() + qty);
                    tblItems.refresh();
                } else {
                    // Create a copy for bill
                    Product billItem = new Product(
                        selected.getId(),
                        selected.getName(),
                        selected.getSku(),
                        selected.getBarcode(),
                        selected.getUnit(),
                        selected.getHsnCode(),
                        selected.getMrp(),
                        selected.getPurchasePrice(),
                        selected.getSalePrice(),
                        selected.getGstRate(),
                        selected.isIgstApplicable(),
                        selected.getReorderLevel(),
                        qty, // Use the entered quantity
                        selected.getCreatedAt(),
                        selected.getUpdatedAt()
                    );
                    billItems.add(billItem);
                }
                
                updateTotals();
                txtBarcode.clear();
                
            } catch(NumberFormatException ex) {
                showAlert("Invalid quantity! Please enter a valid number.");
            }
        });
    }

    // Calculate totals
    private void updateTotals() {
        double subtotal = billItems.stream().mapToDouble(Product::getAmount).sum();
        double gst = subtotal * 0.18; // 18% GST example
        double grandTotal = subtotal + gst;

        txtSubtotal.setText(String.format("₹%.2f", subtotal));
        txtGST.setText(String.format("₹%.2f", gst));
        txtGrandTotal.setText(String.format("₹%.2f", grandTotal));
    }

    // Handle pay button (simple alert)
    private void handlePay() {
        if(billItems.isEmpty()) {
            showAlert("No items in bill!");
            return;
        }
        
        // Update stock quantities
        for (Product billItem : billItems) {
            Product originalProduct = availableProducts.stream()
                .filter(p -> p.getBarcode().equals(billItem.getBarcode()))
                .findFirst()
                .orElse(null);
                
            if (originalProduct != null) {
                double newStock = originalProduct.getQuantity() - billItem.getQuantity();
                originalProduct.setQuantity(newStock);
            }
        }
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Payment Successful");
        alert.setHeaderText("Bill Paid");
        alert.setContentText("Grand Total: " + txtGrandTotal.getText());
        alert.showAndWait();

        // Clear bill
        billItems.clear();
        updateTotals();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}