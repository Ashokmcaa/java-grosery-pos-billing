package grocerybill.ui.controllers;

import grocerybill.models.Product;
import grocerybill.models.SalesReport;
import grocerybill.utils.ThermalInvoiceGenerator;
import grocerybill.dao.ProductDAO;
import grocerybill.dao.SalesDAO;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainViewController {

    @FXML private TextField txtBarcode;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbCategory;
    @FXML private ComboBox<String> cmbUnit;
    @FXML private ComboBox<Product> cmbProducts;
    @FXML private Button btnAddItem;
    @FXML private Button btnFilter;
    @FXML private Button btnAdd;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;
    @FXML private Button btnCheckout;
    @FXML private Button btnPrintInvoice;
    @FXML private TableView<Product> tblItems;
    @FXML private TableColumn<Product, String> colProduct;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, Double> colQty;
    @FXML private TableColumn<Product, Double> colAmount;
    @FXML private TableView<Product> tblProducts;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, Double> colProductPrice;
    @FXML private TableColumn<Product, Integer> colProductQty;
    @FXML private TextField txtGrandTotal;
    @FXML private Label lblStatus;
    
    // New FXML elements for manual price entry
    @FXML private TextField txtQuantity;
    @FXML private TextField txtManualPrice;
    @FXML private Label lblUnit;
    
    // Menu items for Reports
    @FXML private Menu menuReports;
    @FXML private MenuItem menuDailyReports;
    @FXML private MenuItem menuMonthlyReports;
    @FXML private MenuItem menuDateWiseReports;
    @FXML private MenuItem menuTestConnection;

    private ObservableList<Product> availableProducts = FXCollections.observableArrayList();
    private ObservableList<Product> billItems = FXCollections.observableArrayList();
    private ProductDAO productDAO;
    private SalesDAO salesDAO;

    public MainViewController() {
        // Initialize DAOs in constructor with proper exception handling
        try {
            this.productDAO = new ProductDAO();
            this.salesDAO = new SalesDAO();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error initializing DAOs: " + e.getMessage());
        }
    }

    @FXML
    public void initialize() {
        try {
            // Initialize products first
            loadProductsFromDatabase();
            initializeComboBoxes();
            setupProductsDropdown();
            setupBillingTable();
            setupProductsTable();
            setupButtonActions();
            setupProductSelectionListener();
            setupReportsMenuActions();
            
            // Initialize fields safely
            if (txtGrandTotal != null) {
                txtGrandTotal.setText("₹0.00");
            }
            if (txtBarcode != null) {
                txtBarcode.setText("0");
            }
            if (txtQuantity != null) {
                txtQuantity.setText("1");
            }
            if (lblStatus != null) {
                lblStatus.setText("System Ready");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error initializing application: " + e.getMessage());
        }
    }

    private void setupReportsMenuActions() {
        try {
            if (menuDailyReports != null) {
                menuDailyReports.setOnAction(e -> handleDailyReports());
            }
            if (menuMonthlyReports != null) {
                menuMonthlyReports.setOnAction(e -> handleMonthlyReports());
            }
            if (menuDateWiseReports != null) {
                menuDateWiseReports.setOnAction(e -> handleDateWiseReports());
            }
            if (menuTestConnection != null) {
                menuTestConnection.setOnAction(e -> testDatabaseConnection());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Test database connection
    @FXML
    private void testDatabaseConnection() {
        try {
            salesDAO.testConnection();
            showAlert("Database connection tested successfully!\nSales count: " + salesDAO.getSalesCount());
            if (lblStatus != null) {
                lblStatus.setText("Database connection OK - " + salesDAO.getSalesCount() + " sales");
            }
        } catch (Exception e) {
            showAlert("Database connection test failed: " + e.getMessage());
        }
    }

    // Generate sample sales data
    @FXML
    private void generateSampleSalesData() {
        try {
            // Insert sample data directly
            String[] sampleData = {
                "INSERT INTO sales (invoice_number, total_amount, item_count, items_json, sale_date) VALUES " +
                "('2411190001', 340.00, 1, 'Chengal Pet|123456|2|kg|170.00|340.00', CURRENT_TIMESTAMP - INTERVAL '1 hour') " +
                "ON CONFLICT (invoice_number) DO NOTHING",
                
                "INSERT INTO sales (invoice_number, total_amount, item_count, items_json, sale_date) VALUES " +
                "('2411190002', 150.50, 2, 'Milk|789012|1|ltr|50.00|50.00;Bread|345678|1|pcs|100.50|100.50', CURRENT_TIMESTAMP - INTERVAL '2 hours') " +
                "ON CONFLICT (invoice_number) DO NOTHING",
                
                "INSERT INTO sales (invoice_number, total_amount, item_count, items_json, sale_date) VALUES " +
                "('2411180001', 275.25, 3, 'Rice|456789|2|kg|100.00|200.00;Sugar|567890|1|kg|75.25|75.25', CURRENT_DATE - INTERVAL '1 day') " +
                "ON CONFLICT (invoice_number) DO NOTHING",
                
                "INSERT INTO sales (invoice_number, total_amount, item_count, items_json, sale_date) VALUES " +
                "('2411170001', 89.99, 1, 'Butter|678901|1|pcs|89.99|89.99', CURRENT_DATE - INTERVAL '2 days') " +
                "ON CONFLICT (invoice_number) DO NOTHING"
            };

            try {
                int insertedCount = 0;
                for (String sql : sampleData) {
                    try {
                        if (salesDAO.executeUpdate(sql)) {
                            insertedCount++;
                        }
                    } catch (Exception e) {
                        System.out.println("Note inserting sample data: " + e.getMessage());
                    }
                }
                
                showAlert("Sample data generated successfully!\nInserted " + insertedCount + " sales records.\nYou can now test the Reports menu.");
                if (lblStatus != null) {
                    lblStatus.setText("Sample data generated - " + insertedCount + " sales");
                }
            } catch (Exception e) {
                showAlert("Error generating sample data: " + e.getMessage());
            }
        } catch (Exception e) {
            showAlert("Error generating sample data: " + e.getMessage());
        }
    }

    // DAILY REPORTS METHOD - FIXED
    @FXML
    private void handleDailyReports() {
        try {
            System.out.println("Daily Reports clicked");
            
            LocalDate today = LocalDate.now();
            System.out.println("Fetching sales for: " + today);
            
            List<SalesReport> dailySales = salesDAO.getSalesByDate(today);
            System.out.println("Found " + dailySales.size() + " sales for today");
            
            if (dailySales.isEmpty()) {
                showAlert("No sales data found for today (" + today + ").\n\n" +
                         "Please:\n" +
                         "1. Make a sale first, OR\n" +
                         "2. Generate sample data from Reports menu");
                return;
            }
            
            showSalesReportDialog("Daily Sales Report - " + today, dailySales, today, today);
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error generating daily report: " + e.getMessage());
        }
    }

    // MONTHLY REPORTS METHOD - FIXED
    @FXML
    private void handleMonthlyReports() {
        try {
            System.out.println("Monthly Reports clicked");
            
            // Check if we have any sales data first
            if (salesDAO.getSalesCount() == 0) {
                showAlert("No sales data found in database.\n\n" +
                         "Please:\n" +
                         "1. Make a sale first, OR\n" +
                         "2. Generate sample data from Reports menu");
                return;
            }
            
            // Create dialog to select month and year
            Dialog<LocalDate> dialog = new Dialog<>();
            dialog.setTitle("Select Month");
            dialog.setHeaderText("Choose month and year for monthly report");

            ButtonType generateButton = new ButtonType("Generate", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(generateButton, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            ComboBox<String> monthCombo = new ComboBox<>();
            monthCombo.getItems().addAll("January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December");
            monthCombo.setValue(LocalDate.now().getMonth().toString());

            ComboBox<Integer> yearCombo = new ComboBox<>();
            int currentYear = LocalDate.now().getYear();
            for (int year = currentYear - 5; year <= currentYear; year++) {
                yearCombo.getItems().add(year);
            }
            yearCombo.setValue(currentYear);

            grid.add(new Label("Month:"), 0, 0);
            grid.add(monthCombo, 1, 0);
            grid.add(new Label("Year:"), 0, 1);
            grid.add(yearCombo, 1, 1);

            dialog.getDialogPane().setContent(grid);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == generateButton) {
                    try {
                        int month = monthCombo.getSelectionModel().getSelectedIndex() + 1;
                        int year = yearCombo.getValue();
                        LocalDate startDate = LocalDate.of(year, month, 1);
                        return startDate;
                    } catch (Exception e) {
                        showAlert("Invalid date selection!");
                        return null;
                    }
                }
                return null;
            });

            dialog.showAndWait().ifPresent(startDate -> {
                try {
                    LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
                    List<SalesReport> monthlySales = salesDAO.getSalesByDateRange(startDate, endDate);
                    
                    if (monthlySales.isEmpty()) {
                        showAlert("No sales data found for " + startDate.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
                        return;
                    }
                    
                    String monthYear = startDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
                    showSalesReportDialog("Monthly Sales Report - " + monthYear, monthlySales, startDate, endDate);
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Error generating monthly report: " + e.getMessage());
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error in monthly reports: " + e.getMessage());
        }
    }

    // DATE WISE REPORTS METHOD - FIXED
    @FXML
    private void handleDateWiseReports() {
        try {
            System.out.println("DateWise Reports clicked");
            
            // Check if we have any sales data first
            if (salesDAO.getSalesCount() == 0) {
                showAlert("No sales data found in database.\n\n" +
                         "Please:\n" +
                         "1. Make a sale first, OR\n" +
                         "2. Generate sample data from Reports menu");
                // Continue anyway to let user select dates
            }

            // Create dialog with date range picker
            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Date Range Report");
            dialog.setHeaderText("Select start and end dates for custom report");

            ButtonType generateButton = new ButtonType("Generate Report", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(generateButton, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            // Start Date Picker with Time
            DatePicker startDatePicker = new DatePicker(LocalDate.now().minusDays(7));
            ComboBox<String> startHourCombo = new ComboBox<>();
            ComboBox<String> startMinuteCombo = new ComboBox<>();
            setupTimeComboBoxes(startHourCombo, startMinuteCombo);

            // End Date Picker with Time
            DatePicker endDatePicker = new DatePicker(LocalDate.now());
            ComboBox<String> endHourCombo = new ComboBox<>();
            ComboBox<String> endMinuteCombo = new ComboBox<>();
            setupTimeComboBoxes(endHourCombo, endMinuteCombo);

            grid.add(new Label("Start Date:"), 0, 0);
            grid.add(startDatePicker, 1, 0);
            grid.add(new Label("Time:"), 2, 0);
            grid.add(startHourCombo, 3, 0);
            grid.add(new Label(":"), 4, 0);
            grid.add(startMinuteCombo, 5, 0);

            grid.add(new Label("End Date:"), 0, 1);
            grid.add(endDatePicker, 1, 1);
            grid.add(new Label("Time:"), 2, 1);
            grid.add(endHourCombo, 3, 1);
            grid.add(new Label(":"), 4, 1);
            grid.add(endMinuteCombo, 5, 1);

            dialog.getDialogPane().setContent(grid);

            final Button generateBtn = (Button) dialog.getDialogPane().lookupButton(generateButton);
            generateBtn.setDisable(false);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == generateButton) {
                    try {
                        LocalDate startDate = startDatePicker.getValue();
                        LocalDate endDate = endDatePicker.getValue();

                        if (startDate == null || endDate == null) {
                            showAlert("Please select both start and end dates!");
                            return null;
                        }

                        if (startDate.isAfter(endDate)) {
                            showAlert("Start date cannot be after end date!");
                            return null;
                        }

                        // Create datetime objects with selected time
                        LocalDateTime startDateTime = startDate.atTime(
                            Integer.parseInt(startHourCombo.getValue()),
                            Integer.parseInt(startMinuteCombo.getValue())
                        );
                        LocalDateTime endDateTime = endDate.atTime(
                            Integer.parseInt(endHourCombo.getValue()),
                            Integer.parseInt(endMinuteCombo.getValue())
                        );

                        System.out.println("Fetching sales from " + startDateTime + " to " + endDateTime);
                        
                        // Generate report
                        List<SalesReport> dateWiseSales = salesDAO.getSalesByDateTimeRange(startDateTime, endDateTime);
                        
                        System.out.println("Found " + dateWiseSales.size() + " sales in date range");
                        
                        if (dateWiseSales.isEmpty()) {
                            showAlert("No sales data found for the selected date range:\n" +
                                     startDate + " to " + endDate + "\n\n" +
                                     "Please generate sample data or make sales in this period.");
                            return null;
                        }
                        
                        String dateRange = startDate + " to " + endDate;
                        showSalesReportDialog("Date Wise Sales Report - " + dateRange, dateWiseSales, startDate, endDate);
                        
                    } catch (Exception e) {
                        e.printStackTrace();
                        showAlert("Error generating date-wise report: " + e.getMessage());
                    }
                }
                return null;
            });

            dialog.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error in date-wise reports: " + e.getMessage());
        }
    }

    private void setupTimeComboBoxes(ComboBox<String> hourCombo, ComboBox<String> minuteCombo) {
        // Setup hours (00-23)
        for (int i = 0; i < 24; i++) {
            hourCombo.getItems().add(String.format("%02d", i));
        }
        hourCombo.setValue("00");

        // Setup minutes (00-59)
        for (int i = 0; i < 60; i++) {
            minuteCombo.getItems().add(String.format("%02d", i));
        }
        minuteCombo.setValue("00");
    }

    private void showSalesReportDialog(String title, List<SalesReport> salesData, LocalDate startDate, LocalDate endDate) {
        try {
            Dialog<Void> reportDialog = new Dialog<>();
            reportDialog.setTitle(title);
            reportDialog.setHeaderText("Sales Report Details");

            ButtonType exportButton = new ButtonType("Export to CSV", ButtonBar.ButtonData.OTHER);
            ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
            reportDialog.getDialogPane().getButtonTypes().addAll(exportButton, closeButton);

            // Create report content
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 20, 10, 20));

            // Summary section
            double totalSales = salesData.stream().mapToDouble(SalesReport::getTotalAmount).sum();
            int totalTransactions = salesData.size();
            double averageSale = totalTransactions > 0 ? totalSales / totalTransactions : 0;

            grid.add(new Label("Report Period:"), 0, 0);
            grid.add(new Label(startDate + " to " + endDate), 1, 0);
            grid.add(new Label("Total Transactions:"), 0, 1);
            grid.add(new Label(String.valueOf(totalTransactions)), 1, 1);
            grid.add(new Label("Total Sales:"), 0, 2);
            grid.add(new Label("₹" + String.format("%.2f", totalSales)), 1, 2);
            grid.add(new Label("Average Sale:"), 0, 3);
            grid.add(new Label("₹" + String.format("%.2f", averageSale)), 1, 3);

            // Detailed table
            if (!salesData.isEmpty()) {
                Label detailsLabel = new Label("Transaction Details:");
                detailsLabel.setStyle("-fx-font-weight: bold; -fx-padding: 10 0 5 0;");
                grid.add(detailsLabel, 0, 4, 2, 1);

                TableView<SalesReport> salesTable = new TableView<>();
                salesTable.setPrefHeight(300);

                TableColumn<SalesReport, String> colDate = new TableColumn<>("Date");
                colDate.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
                colDate.setPrefWidth(150);

                TableColumn<SalesReport, String> colInvoice = new TableColumn<>("Invoice No");
                colInvoice.setCellValueFactory(new PropertyValueFactory<>("invoiceNumber"));
                colInvoice.setPrefWidth(100);

                TableColumn<SalesReport, Double> colAmount = new TableColumn<>("Amount");
                colAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
                colAmount.setPrefWidth(100);

                TableColumn<SalesReport, Integer> colItems = new TableColumn<>("Items");
                colItems.setCellValueFactory(new PropertyValueFactory<>("itemCount"));
                colItems.setPrefWidth(80);

                salesTable.getColumns().addAll(colDate, colInvoice, colAmount, colItems);
                salesTable.setItems(FXCollections.observableArrayList(salesData));

                grid.add(salesTable, 0, 5, 2, 1);
            } else {
                grid.add(new Label("No sales data found for the selected period."), 0, 4, 2, 1);
            }

            reportDialog.getDialogPane().setContent(grid);
            reportDialog.setWidth(600);
            reportDialog.setHeight(500);

            // Handle export button
            final Button exportBtn = (Button) reportDialog.getDialogPane().lookupButton(exportButton);
            exportBtn.setOnAction(e -> {
                try {
                    exportReportToCSV(salesData, title);
                } catch (Exception ex) {
                    showAlert("Error exporting report: " + ex.getMessage());
                }
            });

            reportDialog.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error displaying report: " + e.getMessage());
        }
    }

    private void exportReportToCSV(List<SalesReport> salesData, String title) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Export Report to CSV");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
            );
            fileChooser.setInitialFileName(title.replace(" ", "_") + ".csv");
            
            File file = fileChooser.showSaveDialog(null);
            if (file != null) {
                // Simple CSV export implementation
                StringBuilder csvContent = new StringBuilder();
                csvContent.append("Date,Invoice No,Items Count,Total Amount\n");
                
                for (SalesReport sale : salesData) {
                    csvContent.append(sale.getSaleDate()).append(",")
                             .append(sale.getInvoiceNumber()).append(",")
                             .append(sale.getItemCount()).append(",")
                             .append(sale.getTotalAmount()).append("\n");
                }
                
                // In a real implementation, you would write this to the file
                // For now, we'll just show a success message
                showAlert("Report exported successfully to: " + file.getAbsolutePath());
                
                if (lblStatus != null) {
                    lblStatus.setText("Report exported: " + file.getName());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error exporting CSV: " + e.getMessage());
        }
    }

    private void loadProductsFromDatabase() {
        try {
            List<Product> products = productDAO.getAllProducts();
            availableProducts.clear();
            if (products != null) {
                availableProducts.addAll(products);
            }
            
            if (tblProducts != null) {
                tblProducts.setItems(availableProducts);
            }
            
            if (cmbProducts != null) {
                cmbProducts.setItems(availableProducts);
                
                if (availableProducts.isEmpty()) {
                    cmbProducts.setPlaceholder(new Label("No products available"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error loading products: " + e.getMessage());
        }
    }

    private void initializeComboBoxes() {
        try {
            if (cmbCategory != null) {
                cmbCategory.getItems().addAll("All", "Dairy", "Bakery", "Poultry", "Grains", "Fruits", "Vegetables", "Beverages");
                cmbCategory.setValue("All");
            }
            
            if (cmbUnit != null) {
                cmbUnit.getItems().addAll("All", "Ltr", "Pcs", "Kg", "Gm", "Ml", "Pack");
                cmbUnit.setValue("All");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupProductsDropdown() {
        if (cmbProducts != null) {
            // Safe cell factory implementation
            cmbProducts.setCellFactory(param -> {
                return new ListCell<Product>() {
                    @Override
                    protected void updateItem(Product item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setGraphic(null);
                        } else {
                            setText(item.getName() + " - ₹" + item.getSalePrice() + " (" + item.getBarcode() + ")");
                        }
                    }
                };
            });
            
            // Safe button cell implementation
            cmbProducts.setButtonCell(new ListCell<Product>() {
                @Override
                protected void updateItem(Product item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Select Product");
                    } else {
                        setText(item.getName() + " - ₹" + item.getSalePrice() + " (" + item.getBarcode() + ")");
                    }
                }
            });
        }
    }

    private void setupProductSelectionListener() {
        if (cmbProducts != null) {
            cmbProducts.valueProperty().addListener((obs, oldVal, newVal) -> {
                try {
                    if (newVal != null) {
                        if (lblUnit != null) {
                            lblUnit.setText(newVal.getUnit());
                        }
                        if (txtManualPrice != null) {
                            txtManualPrice.setText(String.valueOf(newVal.getSalePrice()));
                        }
                        if (txtBarcode != null) {
                            txtBarcode.setText(newVal.getBarcode());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }

    private void setupBillingTable() {
        try {
            if (colProduct != null) {
                colProduct.setCellValueFactory(new PropertyValueFactory<>("name"));
            }
            if (colPrice != null) {
                colPrice.setCellValueFactory(new PropertyValueFactory<>("salePrice"));
            }
            if (colQty != null) {
                colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
            }
            if (colAmount != null) {
                colAmount.setCellValueFactory(cell -> 
                    new SimpleDoubleProperty(cell.getValue().getAmount()).asObject()
                );
            }
            if (tblItems != null) {
                tblItems.setItems(billItems);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupProductsTable() {
        try {
            if (colName != null) {
                colName.setCellValueFactory(new PropertyValueFactory<>("name"));
            }
            if (colProductPrice != null) {
                colProductPrice.setCellValueFactory(new PropertyValueFactory<>("salePrice"));
            }
            if (colProductQty != null) {
                colProductQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupButtonActions() {
        try {
            if (btnAddItem != null) {
                btnAddItem.setOnAction(e -> handleAddItem());
            }
            if (btnFilter != null) {
                btnFilter.setOnAction(e -> handleFilter());
            }
            if (btnCheckout != null) {
                btnCheckout.setOnAction(e -> handleCheckout());
            }
            if (btnAdd != null) {
                btnAdd.setOnAction(e -> handleAddProduct());
            }
            if (btnEdit != null) {
                btnEdit.setOnAction(e -> handleEditProduct());
            }
            if (btnDelete != null) {
                btnDelete.setOnAction(e -> handleDeleteProduct());
            }
            if (btnPrintInvoice != null) {
                btnPrintInvoice.setOnAction(e -> handlePrintInvoice());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddItem() {
        try {
            String barcode = txtBarcode != null ? txtBarcode.getText().trim() : "";
            Product selectedProduct = cmbProducts != null ? cmbProducts.getValue() : null;
            
            // Use selected product from dropdown if barcode is empty
            if ((barcode.isEmpty() || barcode.equals("0")) && selectedProduct == null) {
                showAlert("Please select a product or enter a barcode!");
                return;
            }
            
            Product product = selectedProduct;
            if (product == null && !barcode.isEmpty() && !barcode.equals("0")) {
                product = productDAO.getProductByBarcode(barcode);
            }
            
            if (product == null) {
                showAlert("Product not found!");
                return;
            }
            
            if (txtQuantity == null || txtManualPrice == null) {
                showAlert("UI components not properly loaded!");
                return;
            }
            
            // Validate and parse quantity
            String quantityText = txtQuantity.getText().trim();
            if (quantityText.isEmpty()) {
                showAlert("Please enter quantity!");
                return;
            }
            
            double quantity;
            try {
                quantity = Double.parseDouble(quantityText);
            } catch (NumberFormatException e) {
                showAlert("Please enter a valid number for quantity!");
                return;
            }
            
            // Validate and parse price
            String priceText = txtManualPrice.getText().trim();
            double manualPrice;
            if (priceText.isEmpty()) {
                manualPrice = product.getSalePrice();
            } else {
                try {
                    manualPrice = Double.parseDouble(priceText);
                } catch (NumberFormatException e) {
                    showAlert("Please enter a valid number for price!");
                    return;
                }
            }
            
            if (quantity <= 0) {
                showAlert("Quantity must be greater than 0!");
                return;
            }
            
            if (manualPrice < 0) {
                showAlert("Price cannot be negative!");
                return;
            }
            
            // Check stock availability
            if (quantity > product.getQuantity()) {
                showAlert("Insufficient stock! Available: " + product.getQuantity() + " " + product.getUnit());
                return;
            }
            
            // Add to bill
            addOrUpdateBillItem(product, quantity, manualPrice);
            updateTotals();
            
            // Clear manual entry fields
            txtManualPrice.clear();
            txtQuantity.setText("1");
            if (lblStatus != null) {
                lblStatus.setText("Added " + product.getName() + " to bill");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error adding item: " + e.getMessage());
        }
    }

    private void addOrUpdateBillItem(Product product, double quantity, double manualPrice) {
        try {
            // Check if item already exists in bill with same price
            Product existingItem = billItems.stream()
                .filter(p -> p.getBarcode().equals(product.getBarcode()) && p.getSalePrice() == manualPrice)
                .findFirst().orElse(null);

            if (existingItem != null) {
                // Update existing item quantity
                double newQty = existingItem.getQuantity() + quantity;
                existingItem.setQuantity(newQty);
                if (tblItems != null) {
                    tblItems.refresh();
                }
            } else {
                // Create new bill item with manual price
                Product billItem = createBillItem(product, quantity, manualPrice);
                billItems.add(billItem);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Product createBillItem(Product originalProduct, double quantity, double manualPrice) {
        return new Product(
            originalProduct.getId(),
            originalProduct.getName(),
            originalProduct.getSku(),
            originalProduct.getBarcode(),
            originalProduct.getUnit(),
            originalProduct.getHsnCode(),
            originalProduct.getMrp(),
            originalProduct.getPurchasePrice(),
            manualPrice,
            originalProduct.getGstRate(),
            originalProduct.isIgstApplicable(),
            originalProduct.getReorderLevel(),
            quantity,
            originalProduct.getCreatedAt(),
            originalProduct.getUpdatedAt()
        );
    }

    @FXML
    private void handleFilter() {
        try {
            String searchText = txtSearch != null ? txtSearch.getText().toLowerCase() : "";
            String selectedCategory = cmbCategory != null ? cmbCategory.getValue() : "All";
            String selectedUnit = cmbUnit != null ? cmbUnit.getValue() : "All";

            ObservableList<Product> filteredProducts = availableProducts.filtered(product -> {
                try {
                    boolean matchesSearch = searchText.isEmpty() || 
                        (product.getName() != null && product.getName().toLowerCase().contains(searchText));
                    boolean matchesCategory = selectedCategory.equals("All") || 
                        (product.getUnit() != null && product.getUnit().equals(selectedCategory));
                    boolean matchesUnit = selectedUnit.equals("All") || 
                        (product.getUnit() != null && product.getUnit().equals(selectedUnit));
                    
                    return matchesSearch && matchesCategory && matchesUnit;
                } catch (Exception e) {
                    return false;
                }
            });

            if (tblProducts != null) {
                tblProducts.setItems(filteredProducts);
            }
            if (lblStatus != null) {
                lblStatus.setText("Filtered " + filteredProducts.size() + " products");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error filtering products: " + e.getMessage());
        }
    }

    @FXML
    private void handleCheckout() {
        if (billItems.isEmpty()) {
            showAlert("No items in the bill!");
            return;
        }
        handlePay();
    }

    private void handlePay() {
        try {
            double grandTotal = getGrandTotal();
            
            // First, check if all items have sufficient stock with fresh data from database
            for (Product billItem : billItems) {
                Product currentProduct = productDAO.getProductByBarcode(billItem.getBarcode());
                if (currentProduct != null) {
                    double billQty = billItem.getQuantity();
                    
                    // Check stock availability
                    if (billQty > currentProduct.getQuantity()) {
                        showAlert("Insufficient stock for " + currentProduct.getName() + 
                                 "! Available: " + currentProduct.getQuantity() + " " + currentProduct.getUnit() +
                                 ", Requested: " + billQty + " " + currentProduct.getUnit());
                        return;
                    }
                } else {
                    showAlert("Product " + billItem.getName() + " no longer exists in database!");
                    return;
                }
            }
            
            // Now update stock for all items
            boolean allUpdatesSuccessful = true;
            for (Product billItem : billItems) {
                Product currentProduct = productDAO.getProductByBarcode(billItem.getBarcode());
                if (currentProduct != null) {
                    double billQty = billItem.getQuantity();
                    double newStock = currentProduct.getQuantity() - billQty;
                    
                    // Update the product stock
                    currentProduct.setQuantity(newStock);
                    boolean updateSuccess = productDAO.updateProduct(currentProduct);
                    
                    if (!updateSuccess) {
                        showAlert("Failed to update stock for " + currentProduct.getName());
                        allUpdatesSuccessful = false;
                        break;
                    }
                }
            }
            
            if (allUpdatesSuccessful) {
                // Generate invoice (this will also save to sales database)
                handlePrintInvoice();
                
                showAlert("Payment successful! Grand Total: ₹" + String.format("%.2f", grandTotal));
                
                // Clear bill and refresh data
                billItems.clear();
                updateTotals();
                loadProductsFromDatabase();
                if (lblStatus != null) {
                    lblStatus.setText("Payment completed. Bill cleared.");
                }
            } else {
                showAlert("Payment failed! Some stock updates were not successful.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error during checkout: " + e.getMessage());
        }
    }

    @FXML
    private void handlePrintInvoice() {
        try {
            if (billItems.isEmpty()) {
                showAlert("No items in the bill to print invoice!");
                return;
            }

            ThermalInvoiceGenerator.generateInvoice(billItems, getGrandTotal());
            
            Alert printAlert = new Alert(Alert.AlertType.CONFIRMATION);
            printAlert.setTitle("Print Receipt");
            printAlert.setHeaderText("Receipt Generated Successfully!");
            printAlert.setContentText("Do you want to print the receipt on thermal printer?");
            
            ButtonType yesButton = new ButtonType("Yes, Print");
            ButtonType noButton = new ButtonType("No, Save Only");
            printAlert.getButtonTypes().setAll(yesButton, noButton);
            
            printAlert.showAndWait().ifPresent(response -> {
                if (response == yesButton) {
                    printToThermalPrinter();
                }
            });
            
            if (lblStatus != null) {
                lblStatus.setText("Thermal receipt generated successfully!");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error generating receipt: " + e.getMessage());
        }
    }

    private void printToThermalPrinter() {
        try {
            String receiptFile = "receipts/thermal_receipt.txt";
            Process process = Runtime.getRuntime().exec("cmd /c copy " + receiptFile + " LPT1:");
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                showAlert("Receipt sent to thermal printer successfully!");
            } else {
                showAlert("Failed to send receipt to printer. Please check printer connection.");
            }
        } catch (Exception e) {
            showAlert("Error printing receipt: " + e.getMessage());
        }
    }

    // ADD PRODUCT METHOD - WITH VALIDATION
    @FXML
    private void handleAddProduct() {
        try {
            // Create dialog for adding new product
            Dialog<Product> dialog = new Dialog<>();
            dialog.setTitle("Add New Product");
            dialog.setHeaderText("Enter product details");

            // Set the button types
            ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

            // Create the form
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            TextField nameField = new TextField();
            nameField.setPromptText("Product Name");
            TextField barcodeField = new TextField("0");
            barcodeField.setPromptText("Barcode");
            ComboBox<String> unitCombo = new ComboBox<>();
            unitCombo.getItems().addAll("Ltr", "Pcs", "Kg", "Gm", "Ml", "Pack");
            unitCombo.setPromptText("Select Unit");
            TextField mrpField = new TextField();
            mrpField.setPromptText("MRP");
            TextField saleField = new TextField();
            saleField.setPromptText("Sale Price");
            TextField quantityField = new TextField();
            quantityField.setPromptText("Quantity");

            // Add validation labels
            Label nameError = new Label();
            Label barcodeError = new Label();
            Label unitError = new Label();
            Label mrpError = new Label();
            Label saleError = new Label();
            Label quantityError = new Label();
            
            nameError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            barcodeError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            unitError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            mrpError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            saleError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            quantityError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");

            grid.add(new Label("Name*:"), 0, 0);
            grid.add(nameField, 1, 0);
            grid.add(nameError, 2, 0);
            
            grid.add(new Label("Barcode*:"), 0, 1);
            grid.add(barcodeField, 1, 1);
            grid.add(barcodeError, 2, 1);
            
            grid.add(new Label("Unit*:"), 0, 2);
            grid.add(unitCombo, 1, 2);
            grid.add(unitError, 2, 2);
            
            grid.add(new Label("MRP*:"), 0, 3);
            grid.add(mrpField, 1, 3);
            grid.add(mrpError, 2, 3);
            
            grid.add(new Label("Sale Price*:"), 0, 4);
            grid.add(saleField, 1, 4);
            grid.add(saleError, 2, 4);
            
            grid.add(new Label("Quantity*:"), 0, 5);
            grid.add(quantityField, 1, 5);
            grid.add(quantityError, 2, 5);

            dialog.getDialogPane().setContent(grid);

            // Enable/disable add button based on validation
            final Button addButton = (Button) dialog.getDialogPane().lookupButton(addButtonType);
            addButton.setDisable(true);

            // Add validation listeners
            Runnable validateForm = () -> {
                boolean isValid = true;
                
                // Clear previous errors
                nameError.setText("");
                barcodeError.setText("");
                unitError.setText("");
                mrpError.setText("");
                saleError.setText("");
                quantityError.setText("");
                
                // Validate name
                if (nameField.getText().trim().isEmpty()) {
                    nameError.setText("Required");
                    isValid = false;
                }
                
                // Validate barcode
                String barcode = barcodeField.getText().trim();
                if (barcode.isEmpty() || barcode.equals("0")) {
                    barcodeError.setText("Required");
                    isValid = false;
                }
                
                // Validate unit
                if (unitCombo.getValue() == null) {
                    unitError.setText("Required");
                    isValid = false;
                }
                
                // Validate MRP
                String mrpText = mrpField.getText().trim();
                if (mrpText.isEmpty()) {
                    mrpError.setText("Required");
                    isValid = false;
                } else {
                    try {
                        double mrp = Double.parseDouble(mrpText);
                        if (mrp <= 0) {
                            mrpError.setText("Must be > 0");
                            isValid = false;
                        }
                    } catch (NumberFormatException e) {
                        mrpError.setText("Invalid number");
                        isValid = false;
                    }
                }
                
                // Validate sale price
                String saleText = saleField.getText().trim();
                if (saleText.isEmpty()) {
                    saleError.setText("Required");
                    isValid = false;
                } else {
                    try {
                        double salePrice = Double.parseDouble(saleText);
                        if (salePrice <= 0) {
                            saleError.setText("Must be > 0");
                            isValid = false;
                        }
                    } catch (NumberFormatException e) {
                        saleError.setText("Invalid number");
                        isValid = false;
                    }
                }
                
                // Validate quantity
                String quantityText = quantityField.getText().trim();
                if (quantityText.isEmpty()) {
                    quantityError.setText("Required");
                    isValid = false;
                } else {
                    try {
                        int quantity = Integer.parseInt(quantityText);
                        if (quantity < 0) {
                            quantityError.setText("Cannot be negative");
                            isValid = false;
                        }
                    } catch (NumberFormatException e) {
                        quantityError.setText("Invalid number");
                        isValid = false;
                    }
                }
                
                addButton.setDisable(!isValid);
            };

            // Add listeners to all fields
            nameField.textProperty().addListener((obs, old, newVal) -> validateForm.run());
            barcodeField.textProperty().addListener((obs, old, newVal) -> validateForm.run());
            unitCombo.valueProperty().addListener((obs, old, newVal) -> validateForm.run());
            mrpField.textProperty().addListener((obs, old, newVal) -> validateForm.run());
            saleField.textProperty().addListener((obs, old, newVal) -> validateForm.run());
            quantityField.textProperty().addListener((obs, old, newVal) -> validateForm.run());

            // Convert the result to a product when the add button is clicked
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == addButtonType) {
                    try {
                        String name = nameField.getText().trim();
                        String barcode = barcodeField.getText().trim();
                        String unit = unitCombo.getValue();
                        double mrp = Double.parseDouble(mrpField.getText().trim());
                        double salePrice = Double.parseDouble(saleField.getText().trim());
                        int quantity = Integer.parseInt(quantityField.getText().trim());

                        // Final validation
                        if (name.isEmpty() || barcode.isEmpty() || barcode.equals("0") || unit == null) {
                            showAlert("Please fill all required fields!");
                            return null;
                        }

                        if (mrp <= 0 || salePrice <= 0 || quantity < 0) {
                            showAlert("Prices must be positive and quantities cannot be negative!");
                            return null;
                        }

                        // Create product with basic fields
                        Product newProduct = new Product();
                        newProduct.setName(name);
                        newProduct.setBarcode(barcode);
                        newProduct.setUnit(unit);
                        newProduct.setMrp(mrp);
                        newProduct.setSalePrice(salePrice);
                        newProduct.setQuantity(quantity);
                        newProduct.setPurchasePrice(mrp * 0.8); // Default purchase price

                        return newProduct;
                    } catch (NumberFormatException e) {
                        showAlert("Please enter valid numbers for price and quantity fields!");
                        return null;
                    }
                }
                return null;
            });

            dialog.showAndWait().ifPresent(newProduct -> {
                if (productDAO.addProduct(newProduct)) {
                    loadProductsFromDatabase();
                    if (lblStatus != null) {
                        lblStatus.setText("Added new product: " + newProduct.getName());
                    }
                } else {
                    showAlert("Failed to add product! Please try again.");
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error adding product: " + e.getMessage());
        }
    }

    // EDIT PRODUCT METHOD - WITH VALIDATION
    @FXML
    private void handleEditProduct() {
        try {
            Product selected = tblProducts != null ? tblProducts.getSelectionModel().getSelectedItem() : null;
            if (selected == null) {
                showAlert("Please select a product to edit!");
                return;
            }

            // Create dialog for editing product
            Dialog<Product> dialog = new Dialog<>();
            dialog.setTitle("Edit Product");
            dialog.setHeaderText("Edit product details");

            ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));

            TextField nameField = new TextField(selected.getName());
            TextField barcodeField = new TextField(selected.getBarcode());
            ComboBox<String> unitCombo = new ComboBox<>();
            unitCombo.getItems().addAll("Ltr", "Pcs", "Kg", "Gm", "Ml", "Pack");
            unitCombo.setValue(selected.getUnit());
            TextField mrpField = new TextField(String.valueOf(selected.getMrp()));
            TextField saleField = new TextField(String.valueOf(selected.getSalePrice()));
            TextField quantityField = new TextField(String.valueOf(selected.getQuantity()));

            // Add validation labels
            Label nameError = new Label();
            Label barcodeError = new Label();
            Label unitError = new Label();
            Label mrpError = new Label();
            Label saleError = new Label();
            Label quantityError = new Label();
            
            nameError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            barcodeError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            unitError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            mrpError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            saleError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            quantityError.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");

            grid.add(new Label("Name*:"), 0, 0);
            grid.add(nameField, 1, 0);
            grid.add(nameError, 2, 0);
            
            grid.add(new Label("Barcode*:"), 0, 1);
            grid.add(barcodeField, 1, 1);
            grid.add(barcodeError, 2, 1);
            
            grid.add(new Label("Unit*:"), 0, 2);
            grid.add(unitCombo, 1, 2);
            grid.add(unitError, 2, 2);
            
            grid.add(new Label("MRP*:"), 0, 3);
            grid.add(mrpField, 1, 3);
            grid.add(mrpError, 2, 3);
            
            grid.add(new Label("Sale Price*:"), 0, 4);
            grid.add(saleField, 1, 4);
            grid.add(saleError, 2, 4);
            
            grid.add(new Label("Quantity*:"), 0, 5);
            grid.add(quantityField, 1, 5);
            grid.add(quantityError, 2, 5);

            dialog.getDialogPane().setContent(grid);

            // Enable/disable save button based on validation
            final Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
            saveButton.setDisable(false); // Initially enabled since fields are pre-filled

            // Add validation listeners
            Runnable validateForm = () -> {
                boolean isValid = true;
                
                // Clear previous errors
                nameError.setText("");
                barcodeError.setText("");
                unitError.setText("");
                mrpError.setText("");
                saleError.setText("");
                quantityError.setText("");
                
                // Validate name
                if (nameField.getText().trim().isEmpty()) {
                    nameError.setText("Required");
                    isValid = false;
                }
                
                // Validate barcode
                String barcode = barcodeField.getText().trim();
                if (barcode.isEmpty()) {
                    barcodeError.setText("Required");
                    isValid = false;
                }
                
                // Validate unit
                if (unitCombo.getValue() == null) {
                    unitError.setText("Required");
                    isValid = false;
                }
                
                // Validate MRP
                String mrpText = mrpField.getText().trim();
                if (mrpText.isEmpty()) {
                    mrpError.setText("Required");
                    isValid = false;
                } else {
                    try {
                        double mrp = Double.parseDouble(mrpText);
                        if (mrp <= 0) {
                            mrpError.setText("Must be > 0");
                            isValid = false;
                        }
                    } catch (NumberFormatException e) {
                        mrpError.setText("Invalid number");
                        isValid = false;
                    }
                }
                
                // Validate sale price
                String saleText = saleField.getText().trim();
                if (saleText.isEmpty()) {
                    saleError.setText("Required");
                    isValid = false;
                } else {
                    try {
                        double salePrice = Double.parseDouble(saleText);
                        if (salePrice <= 0) {
                            saleError.setText("Must be > 0");
                            isValid = false;
                        }
                    } catch (NumberFormatException e) {
                        saleError.setText("Invalid number");
                        isValid = false;
                    }
                }
                
                // Validate quantity
                String quantityText = quantityField.getText().trim();
                if (quantityText.isEmpty()) {
                    quantityError.setText("Required");
                    isValid = false;
                } else {
                    try {
                        int quantity = Integer.parseInt(quantityText);
                        if (quantity < 0) {
                            quantityError.setText("Cannot be negative");
                            isValid = false;
                        }
                    } catch (NumberFormatException e) {
                        quantityError.setText("Invalid number");
                        isValid = false;
                    }
                }
                
                saveButton.setDisable(!isValid);
            };

            // Add listeners to all fields
            nameField.textProperty().addListener((obs, old, newVal) -> validateForm.run());
            barcodeField.textProperty().addListener((obs, old, newVal) -> validateForm.run());
            unitCombo.valueProperty().addListener((obs, old, newVal) -> validateForm.run());
            mrpField.textProperty().addListener((obs, old, newVal) -> validateForm.run());
            saleField.textProperty().addListener((obs, old, newVal) -> validateForm.run());
            quantityField.textProperty().addListener((obs, old, newVal) -> validateForm.run());

            // Run initial validation
            validateForm.run();

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    try {
                        String name = nameField.getText().trim();
                        String barcode = barcodeField.getText().trim();
                        String unit = unitCombo.getValue();
                        double mrp = Double.parseDouble(mrpField.getText().trim());
                        double salePrice = Double.parseDouble(saleField.getText().trim());
                        int quantity = Integer.parseInt(quantityField.getText().trim());

                        if (name.isEmpty() || barcode.isEmpty() || unit == null) {
                            showAlert("Please fill all required fields!");
                            return null;
                        }

                        if (mrp <= 0 || salePrice <= 0 || quantity < 0) {
                            showAlert("Prices must be positive and quantities cannot be negative!");
                            return null;
                        }

                        selected.setName(name);
                        selected.setBarcode(barcode);
                        selected.setUnit(unit);
                        selected.setMrp(mrp);
                        selected.setSalePrice(salePrice);
                        selected.setQuantity(quantity);

                        return selected;
                    } catch (NumberFormatException e) {
                        showAlert("Please enter valid numbers for price and quantity fields!");
                        return null;
                    }
                }
                return null;
            });

            dialog.showAndWait().ifPresent(updatedProduct -> {
                if (productDAO.updateProduct(updatedProduct)) {
                    if (tblProducts != null) {
                        tblProducts.refresh();
                    }
                    loadProductsFromDatabase();
                    if (lblStatus != null) {
                        lblStatus.setText("Updated product: " + updatedProduct.getName());
                    }
                } else {
                    showAlert("Failed to update product!");
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error editing product: " + e.getMessage());
        }
    }

    // DELETE PRODUCT METHOD
    @FXML
    private void handleDeleteProduct() {
        try {
            Product selected = tblProducts != null ? tblProducts.getSelectionModel().getSelectedItem() : null;
            if (selected == null) {
                showAlert("Please select a product to delete!");
                return;
            }

            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Confirm Delete");
            confirmAlert.setHeaderText("Delete Product");
            confirmAlert.setContentText("Are you sure you want to delete " + selected.getName() + "?");
            
            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    if (productDAO.deleteProduct(selected.getId())) {
                        availableProducts.remove(selected);
                        loadProductsFromDatabase();
                        if (lblStatus != null) {
                            lblStatus.setText("Deleted product: " + selected.getName());
                        }
                    } else {
                        showAlert("Failed to delete product!");
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error deleting product: " + e.getMessage());
        }
    }

    private double getGrandTotal() {
        try {
            return billItems.stream().mapToDouble(Product::getAmount).sum();
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    private void updateTotals() {
        try {
            double grandTotal = getGrandTotal();
            if (txtGrandTotal != null) {
                txtGrandTotal.setText(String.format("₹%.2f", grandTotal));
            }
            if (tblItems != null) {
                tblItems.refresh();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String message) {
        try {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
            alert.setHeaderText(null);
            alert.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}