package grocerybill.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.scene.Node;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleObjectProperty;


public class ProductController implements Initializable {

    // FXML controls
    @FXML private TextField txtSearch;
    @FXML private Button btnSearch;
    @FXML private Button btnRefresh;
    @FXML private Button btnExport;
    @FXML private TableView<ProductModel> tblProducts;
    @FXML private TableColumn<ProductModel, Integer> colPId;
    @FXML private TableColumn<ProductModel, String> colPName;
    @FXML private TableColumn<ProductModel, String> colPBarcode;
    @FXML private TableColumn<ProductModel, String> colPCategory;
    @FXML private TableColumn<ProductModel, Double> colPPrice;
    @FXML private TableColumn<ProductModel, Integer> colPStock;
    @FXML private TableColumn<ProductModel, ProductModel> colPAction;
    @FXML private Pagination pagination;

    // Form fields (right pane)
    @FXML private TextField txtName;
    @FXML private TextField txtBarcode;
    @FXML private ComboBox<String> cmbCategory;
    @FXML private ComboBox<String> cmbUnit;
    @FXML private TextField txtPurchasePrice;
    @FXML private TextField txtSellingPrice;
    @FXML private TextField txtStock;
    @FXML private TextField txtReorder;
    @FXML private TextField txtGST;
    @FXML private TextField txtHSN;
    @FXML private TextArea txtDescription;
    @FXML private ImageView imgProduct;
    @FXML private Button btnLoadImage;
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnImportCSV;
    @FXML private Button btnClearForm;
    @FXML private Label lblStatus;

    // Data
    private final ObservableList<ProductModel> allProducts = FXCollections.observableArrayList();
    private final ObservableList<ProductModel> currentPageItems = FXCollections.observableArrayList();
    private final AtomicInteger nextId = new AtomicInteger(1);
    private ProductModel editingProduct = null;

    // Pagination
    private static final int ROWS_PER_PAGE = 20;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Setup category/unit comboboxes (same as FXML defaults)
        List<String> categories = Arrays.asList("Groceries", "Beverages", "Bakery", "Personal Care", "Household");
        cmbCategory.setItems(FXCollections.observableArrayList(categories));
        cmbUnit.setItems(FXCollections.observableArrayList("Piece", "Kg", "Gram", "Litre", "Pack"));

        // Table columns
        colPId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPBarcode.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        colPCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colPPrice.setCellValueFactory(new PropertyValueFactory<>("sellingPrice"));
        colPStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        // Action column with Edit/Delete buttons
        colPAction.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue()));
        colPAction.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(ProductModel product, boolean empty) {
                super.updateItem(product, empty);
                if (empty || product == null) {
                    setGraphic(null);
                    return;
                }
                Button btnEdit = new Button("Edit");
                Button btnDel = new Button("Delete");
                btnEdit.setOnAction(e -> loadProductToForm(product));
                btnDel.setOnAction(e -> {
                    boolean confirmed = confirmDialog("Delete Product", "Delete product '" + product.getName() + "'?");
                    if (confirmed) {
                        allProducts.remove(product);
                        refreshTable();
                        showStatus("Product deleted.");
                    }
                });
                HBox h = new HBox(6, btnEdit, btnDel);
                h.setPadding(new Insets(2));
                setGraphic(h);
            }
        });

        tblProducts.setItems(currentPageItems);

        // sample data
        seedSampleProducts();

        // setup pagination
        int pageCount = (int) Math.ceil((double) allProducts.size() / ROWS_PER_PAGE);
        pagination.setPageCount(Math.max(pageCount, 1));
        pagination.setPageFactory(this::createPage);

        // table selection -> load to form
        tblProducts.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) loadProductToForm(newV);
        });

        showStatus("Ready");
    }

    // ------------------------
    // Actions
    // ------------------------

    @FXML
    private void handleSearch(ActionEvent event) {
        String q = txtSearch.getText();
        List<ProductModel> filtered;
        if (q == null || q.trim().isEmpty()) {
            filtered = new ArrayList<>(allProducts);
        } else {
            String key = q.trim().toLowerCase();
            filtered = allProducts.stream()
                    .filter(p -> p.getName().toLowerCase().contains(key)
                            || (p.getBarcode() != null && p.getBarcode().toLowerCase().contains(key))
                            || (p.getCategory() != null && p.getCategory().toLowerCase().contains(key)))
                    .collect(Collectors.toList());
        }
        updatePaginationWithList(filtered);
        showStatus("Search returned " + filtered.size() + " items.");
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        txtSearch.clear();
        updatePaginationWithList(new ArrayList<>(allProducts));
        showStatus("Refreshed.");
    }

    @FXML
    private void handleExportCSV(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fc.setInitialFileName("products.csv");
        File file = fc.showSaveDialog(getWindow());
        if (file == null) return;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            // header
            bw.write("id,name,barcode,category,unit,purchasePrice,sellingPrice,stock,reorder,gst,hsn,description,imagePath");
            bw.newLine();
            for (ProductModel p : allProducts) {
                String line = String.join(",",
                        String.valueOf(p.getId()),
                        escapeCsv(p.getName()),
                        escapeCsv(Optional.ofNullable(p.getBarcode()).orElse("")),
                        escapeCsv(Optional.ofNullable(p.getCategory()).orElse("")),
                        escapeCsv(Optional.ofNullable(p.getUnit()).orElse("")),
                        String.valueOf(p.getPurchasePrice()),
                        String.valueOf(p.getSellingPrice()),
                        String.valueOf(p.getStock()),
                        String.valueOf(p.getReorderLevel()),
                        String.valueOf(p.getGst()),
                        escapeCsv(Optional.ofNullable(p.getHsn()).orElse("")),
                        escapeCsv(Optional.ofNullable(p.getDescription()).orElse("")),
                        escapeCsv(Optional.ofNullable(p.getImagePath()).orElse(""))
                );
                bw.write(line);
                bw.newLine();
            }
            showStatus("Exported " + allProducts.size() + " products to CSV.");
        } catch (IOException ex) {
            showAlert("Export failed", ex.getMessage());
        }
    }

    @FXML
    private void handleLoadImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File src = fc.showOpenDialog(getWindow());
        if (src == null) return;
        try {
            // copy to temp directory inside user.home/.grocerypos_images (optional)
            File destDir = new File(System.getProperty("user.home"), ".grocerypos_images");
            if (!destDir.exists()) destDir.mkdirs();
            File dest = new File(destDir, System.currentTimeMillis() + "_" + src.getName());
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            imgProduct.setImage(new Image(dest.toURI().toString()));
            imgProduct.setUserData(dest.getAbsolutePath()); // store path in view for saving later
            showStatus("Image loaded.");
        } catch (IOException ex) {
            showAlert("Image load failed", ex.getMessage());
        }
    }

    @FXML
    private void handleAddProduct(ActionEvent event) {
        try {
            ProductModel p = readFormToProduct(false);
            p.setId(nextId.getAndIncrement());
            allProducts.add(0, p); // add at top
            updatePaginationWithList(new ArrayList<>(allProducts));
            clearForm();
            showStatus("Product added.");
        } catch (IllegalArgumentException ex) {
            showAlert("Validation error", ex.getMessage());
        }
    }

    @FXML
    private void handleUpdateProduct(ActionEvent event) {
        if (editingProduct == null) {
            showAlert("No selection", "Please select a product to update.");
            return;
        }
        try {
            ProductModel updated = readFormToProduct(true);
            // copy fields into editingProduct
            editingProduct.setName(updated.getName());
            editingProduct.setBarcode(updated.getBarcode());
            editingProduct.setCategory(updated.getCategory());
            editingProduct.setUnit(updated.getUnit());
            editingProduct.setPurchasePrice(updated.getPurchasePrice());
            editingProduct.setSellingPrice(updated.getSellingPrice());
            editingProduct.setStock(updated.getStock());
            editingProduct.setReorderLevel(updated.getReorderLevel());
            editingProduct.setGst(updated.getGst());
            editingProduct.setHsn(updated.getHsn());
            editingProduct.setDescription(updated.getDescription());
            editingProduct.setImagePath(updated.getImagePath());
            tblProducts.refresh();
            showStatus("Product updated.");
        } catch (IllegalArgumentException ex) {
            showAlert("Validation error", ex.getMessage());
        }
    }

    @FXML
    private void handleDeleteProduct(ActionEvent event) {
        ProductModel sel = tblProducts.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert("No selection", "Select a product to delete.");
            return;
        }
        boolean confirmed = confirmDialog("Delete Product", "Delete product '" + sel.getName() + "'?");
        if (confirmed) {
            allProducts.remove(sel);
            updatePaginationWithList(new ArrayList<>(allProducts));
            clearForm();
            showStatus("Product deleted.");
        }
    }

    @FXML
    private void handleImportCSV(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fc.showOpenDialog(getWindow());
        if (file == null) return;
        int added = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] cols = parseCsvLine(line);
                if (cols.length < 12) continue;
                ProductModel p = new ProductModel();
                p.setId(nextId.getAndIncrement());
                p.setName(cols[1]);
                p.setBarcode(cols[2]);
                p.setCategory(cols[3]);
                p.setUnit(cols[4]);
                p.setPurchasePrice(parseDoubleSafe(cols[5]));
                p.setSellingPrice(parseDoubleSafe(cols[6]));
                p.setStock(parseIntSafe(cols[7]));
                p.setReorderLevel(parseIntSafe(cols[8]));
                p.setGst(parseDoubleSafe(cols[9]));
                p.setHsn(cols[10]);
                p.setDescription(cols[11]);
                // image path may be cols[12] if provided
                if (cols.length > 12) p.setImagePath(cols[12]);
                allProducts.add(p);
                added++;
            }
            updatePaginationWithList(new ArrayList<>(allProducts));
            showStatus("Imported " + added + " products.");
        } catch (IOException ex) {
            showAlert("Import failed", ex.getMessage());
        }
    }

    @FXML
    private void handleClearForm(ActionEvent event) {
        clearForm();
    }

    // ------------------------
    // Helpers
    // ------------------------

    private Node createPage(int pageIndex) {
        int fromIndex = pageIndex * ROWS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, allProducts.size());
        currentPageItems.setAll(allProducts.subList(fromIndex, toIndex));
        return tblProducts;
    }

    private void updatePaginationWithList(List<ProductModel> list) {
        allProducts.setAll(list);
        int pageCount = (int) Math.ceil((double) allProducts.size() / ROWS_PER_PAGE);
        pagination.setPageCount(Math.max(pageCount, 1));
        pagination.setCurrentPageIndex(0);
        createPage(0);
    }

    private void refreshTable() {
        updatePaginationWithList(new ArrayList<>(allProducts));
    }

    private void seedSampleProducts() {
        allProducts.clear();
        allProducts.add(new ProductModel(nextId.getAndIncrement(), "Milk 1L", "123456", "Groceries", "Litre", 35.0, 45.0, 50, 10, 0.0, "HSN001", "Fresh milk", null));
        allProducts.add(new ProductModel(nextId.getAndIncrement(), "Bread", "987654", "Bakery", "Piece", 20.0, 30.0, 40, 5, 0.0, "HSN002", "Brown bread", null));
        allProducts.add(new ProductModel(nextId.getAndIncrement(), "Apple", "apple", "Produce", "Piece", 8.0, 10.0, 200, 20, 0.0, "HSN003", "Fresh apple", null));
        // add more if needed
    }

    private void loadProductToForm(ProductModel p) {
        if (p == null) return;
        editingProduct = p;
        txtName.setText(p.getName());
        txtBarcode.setText(Optional.ofNullable(p.getBarcode()).orElse(""));
        cmbCategory.getSelectionModel().select(Optional.ofNullable(p.getCategory()).orElse(""));
        cmbUnit.getSelectionModel().select(Optional.ofNullable(p.getUnit()).orElse(""));
        txtPurchasePrice.setText(String.valueOf(p.getPurchasePrice()));
        txtSellingPrice.setText(String.valueOf(p.getSellingPrice()));
        txtStock.setText(String.valueOf(p.getStock()));
        txtReorder.setText(String.valueOf(p.getReorderLevel()));
        txtGST.setText(String.valueOf(p.getGst()));
        txtHSN.setText(Optional.ofNullable(p.getHsn()).orElse(""));
        txtDescription.setText(Optional.ofNullable(p.getDescription()).orElse(""));
        if (p.getImagePath() != null && !p.getImagePath().isEmpty()) {
            try { imgProduct.setImage(new Image(new File(p.getImagePath()).toURI().toString())); }
            catch (Exception ex) { imgProduct.setImage(null); }
            imgProduct.setUserData(p.getImagePath());
        } else {
            imgProduct.setImage(null);
            imgProduct.setUserData(null);
        }
        showStatus("Loaded product for editing: " + p.getName());
    }

    private void clearForm() {
        editingProduct = null;
        txtName.clear();
        txtBarcode.clear();
        cmbCategory.getSelectionModel().clearSelection();
        cmbUnit.getSelectionModel().clearSelection();
        txtPurchasePrice.clear();
        txtSellingPrice.clear();
        txtStock.clear();
        txtReorder.clear();
        txtGST.setText("0");
        txtHSN.clear();
        txtDescription.clear();
        imgProduct.setImage(null);
        imgProduct.setUserData(null);
        tblProducts.getSelectionModel().clearSelection();
        showStatus("Form cleared.");
    }

    private ProductModel readFormToProduct(boolean forUpdate) {
        String name = Optional.ofNullable(txtName.getText()).orElse("").trim();
        if (name.isEmpty()) throw new IllegalArgumentException("Product name is required.");
        ProductModel p = forUpdate && editingProduct != null ? editingProduct : new ProductModel();
        p.setName(name);
        p.setBarcode(Optional.ofNullable(txtBarcode.getText()).orElse("").trim());
        p.setCategory(cmbCategory.getSelectionModel().getSelectedItem());
        p.setUnit(cmbUnit.getSelectionModel().getSelectedItem());
        p.setPurchasePrice(parseDoubleSafe(txtPurchasePrice.getText()));
        p.setSellingPrice(parseDoubleSafe(txtSellingPrice.getText()));
        p.setStock(parseIntSafe(txtStock.getText()));
        p.setReorderLevel(parseIntSafe(txtReorder.getText()));
        p.setGst(parseDoubleSafe(txtGST.getText()));
        p.setHsn(Optional.ofNullable(txtHSN.getText()).orElse("").trim());
        p.setDescription(Optional.ofNullable(txtDescription.getText()).orElse("").trim());
        Object imgPath = imgProduct.getUserData();
        p.setImagePath(imgPath == null ? null : imgPath.toString());
        return p;
    }

    private double parseDoubleSafe(String s) {
        try { return s == null || s.trim().isEmpty() ? 0.0 : Double.parseDouble(s.trim()); }
        catch (NumberFormatException ex) { return 0.0; }
    }

    private int parseIntSafe(String s) {
        try { return s == null || s.trim().isEmpty() ? 0 : Integer.parseInt(s.trim()); }
        catch (NumberFormatException ex) { return 0; }
    }

    private boolean confirmDialog(String title, String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        Optional<ButtonType> res = a.showAndWait();
        return res.isPresent() && res.get() == ButtonType.OK;
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    private void showStatus(String msg) {
        lblStatus.setText(msg);
    }

    private Window getWindow() {
        if (btnAdd != null && btnAdd.getScene() != null) return btnAdd.getScene().getWindow();
        if (tblProducts != null && tblProducts.getScene() != null) return tblProducts.getScene().getWindow();
        return null;
    }

    // CSV helpers
    private String escapeCsv(String v) {
        if (v == null) return "";
        String s = v.replace("\"", "\"\"");
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            s = "\"" + s + "\"";
        }
        return s;
    }

    private String[] parseCsvLine(String line) {
        // simple CSV parse (handles quoted fields)
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                parts.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        parts.add(cur.toString());
        return parts.toArray(new String[0]);
    }

    private int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception ex) { return def; }
    }

    // ------------------------
    // ProductModel inner class
    // ------------------------
    public static class ProductModel {
        private int id;
        private String name;
        private String barcode;
        private String category;
        private String unit;
        private double purchasePrice;
        private double sellingPrice;
        private int stock;
        private int reorderLevel;
        private double gst;
        private String hsn;
        private String description;
        private String imagePath;

        public ProductModel() { }

        public ProductModel(int id, String name, String barcode, String category, String unit,
                            double purchasePrice, double sellingPrice, int stock, int reorderLevel,
                            double gst, String hsn, String description, String imagePath) {
            this.id = id; this.name = name; this.barcode = barcode; this.category = category; this.unit = unit;
            this.purchasePrice = purchasePrice; this.sellingPrice = sellingPrice; this.stock = stock;
            this.reorderLevel = reorderLevel; this.gst = gst; this.hsn = hsn; this.description = description;
            this.imagePath = imagePath;
        }

        // getters / setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getBarcode() { return barcode; }
        public void setBarcode(String barcode) { this.barcode = barcode; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
        public double getPurchasePrice() { return purchasePrice; }
        public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
        public double getSellingPrice() { return sellingPrice; }
        public void setSellingPrice(double sellingPrice) { this.sellingPrice = sellingPrice; }
        public int getStock() { return stock; }
        public void setStock(int stock) { this.stock = stock; }
        public int getReorderLevel() { return reorderLevel; }
        public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
        public double getGst() { return gst; }
        public void setGst(double gst) { this.gst = gst; }
        public String getHsn() { return hsn; }
        public void setHsn(String hsn) { this.hsn = hsn; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getImagePath() { return imagePath; }
        public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    }
}
