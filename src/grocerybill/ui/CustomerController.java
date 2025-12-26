package grocerybill.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.scene.Node;

import java.io.*;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleObjectProperty;


/**
 * CustomerController.java
 * - Handles customer list, search, pagination, add/update/delete
 * - CSV import/export, points add/redeem
 * - Replace in-memory list with DB calls as needed (TODO markers)
 */
public class CustomerController implements Initializable {

    // FXML controls
    @FXML private TextField txtSearch;
    @FXML private Button btnSearch;
    @FXML private Button btnRefresh;
    @FXML private Button btnExport;
    @FXML private TableView<CustomerModel> tblCustomers;
    @FXML private TableColumn<CustomerModel, Integer> colCId;
    @FXML private TableColumn<CustomerModel, String> colCName;
    @FXML private TableColumn<CustomerModel, String> colCPhone;
    @FXML private TableColumn<CustomerModel, String> colCEmail;
    @FXML private TableColumn<CustomerModel, Integer> colCPoints;
    @FXML private TableColumn<CustomerModel, CustomerModel> colCAction;
    @FXML private Pagination pagination;

    // form fields
    @FXML private TextField txtName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPoints;
    @FXML private DatePicker dtpDob;
    @FXML private TextArea txtAddress;
    @FXML private TextArea txtNotes;
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnImport;
    @FXML private Button btnClearForm;
    @FXML private Label lblStatus;

    // data
    private final ObservableList<CustomerModel> allCustomers = FXCollections.observableArrayList();
    private final ObservableList<CustomerModel> currentPageItems = FXCollections.observableArrayList();
    private final AtomicInteger nextId = new AtomicInteger(1);
    private CustomerModel editingCustomer = null;

    // pagination settings
    private static final int ROWS_PER_PAGE = 20;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // setup table columns
        colCId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colCEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colCPoints.setCellValueFactory(new PropertyValueFactory<>("points"));

        // action column - CORRECTED
        colCAction.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue()));
        colCAction.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(CustomerModel customer, boolean empty) {
                super.updateItem(customer, empty);
                if (empty || customer == null) {
                    setGraphic(null);
                    return;
                }
                Button btnEdit = new Button("Edit");
                Button btnDel = new Button("Delete");
                Button btnDetails = new Button("Details");
                btnEdit.setOnAction(e -> loadCustomerToForm(customer));
                btnDel.setOnAction(e -> {
                    boolean conf = confirmDialog("Delete Customer", "Delete customer '" + customer.getName() + "'?");
                    if (conf) {
                        allCustomers.remove(customer);
                        refreshTable();
                        showStatus("Customer deleted.");
                    }
                });
                btnDetails.setOnAction(e -> showCustomerDetails(customer));
                HBox h = new HBox(6, btnEdit, btnDetails, btnDel);
                h.setPadding(new Insets(2));
                setGraphic(h);
            }
        });

        tblCustomers.setItems(currentPageItems);

        // sample data (replace with DB load)
        seedSampleCustomers();

        // pagination init
        int pageCount = (int) Math.ceil((double) allCustomers.size() / ROWS_PER_PAGE);
        pagination.setPageCount(Math.max(pageCount, 1));
        pagination.setPageFactory(this::createPage);

        // selection to form
        tblCustomers.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) loadCustomerToForm(newV);
        });

        showStatus("Ready");
    }

    // ----------------- FXML handlers -----------------

    @FXML
    private void handleSearch(ActionEvent event) {
        String q = txtSearch.getText();
        List<CustomerModel> filtered;
        if (q == null || q.trim().isEmpty()) {
            filtered = new ArrayList<>(allCustomers);
        } else {
            String key = q.trim().toLowerCase();
            filtered = allCustomers.stream()
                    .filter(c -> c.getName().toLowerCase().contains(key)
                            || (c.getPhone() != null && c.getPhone().toLowerCase().contains(key))
                            || (c.getEmail() != null && c.getEmail().toLowerCase().contains(key)))
                    .collect(Collectors.toList());
        }
        updatePaginationWithList(filtered);
        showStatus("Search returned " + filtered.size() + " customers.");
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        txtSearch.clear();
        updatePaginationWithList(new ArrayList<>(allCustomers));
        showStatus("Refreshed.");
    }

    @FXML
    private void handleExportCSV(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fc.setInitialFileName("customers.csv");
        File file = fc.showSaveDialog(getWindow());
        if (file == null) return;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write("id,name,phone,email,points,dob,address,notes");
            bw.newLine();
            for (CustomerModel c : allCustomers) {
                String line = String.join(",",
                        String.valueOf(c.getId()),
                        escapeCsv(c.getName()),
                        escapeCsv(Optional.ofNullable(c.getPhone()).orElse("")),
                        escapeCsv(Optional.ofNullable(c.getEmail()).orElse("")),
                        String.valueOf(c.getPoints()),
                        Optional.ofNullable(c.getDob()).map(LocalDate::toString).orElse(""),
                        escapeCsv(Optional.ofNullable(c.getAddress()).orElse("")),
                        escapeCsv(Optional.ofNullable(c.getNotes()).orElse(""))
                );
                bw.write(line);
                bw.newLine();
            }
            showStatus("Exported " + allCustomers.size() + " customers to CSV.");
        } catch (IOException ex) {
            showAlert("Export failed", ex.getMessage());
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
                if (cols.length < 5) continue;
                CustomerModel c = new CustomerModel();
                c.setId(nextId.getAndIncrement());
                c.setName(cols[1]);
                c.setPhone(cols.length > 2 ? cols[2] : "");
                c.setEmail(cols.length > 3 ? cols[3] : "");
                c.setPoints(cols.length > 4 ? parseIntSafe(cols[4]) : 0);
                if (cols.length > 5 && !cols[5].isEmpty()) c.setDob(LocalDate.parse(cols[5]));
                if (cols.length > 6) c.setAddress(cols[6]);
                if (cols.length > 7) c.setNotes(cols[7]);
                allCustomers.add(c);
                added++;
            }
            refreshTable();
            showStatus("Imported " + added + " customers.");
        } catch (IOException ex) {
            showAlert("Import failed", ex.getMessage());
        }
    }

    @FXML
    private void handleAddCustomer(ActionEvent event) {
        try {
            CustomerModel c = readFormToCustomer(false);
            c.setId(nextId.getAndIncrement());
            allCustomers.add(0, c);
            updatePaginationWithList(new ArrayList<>(allCustomers));
            clearForm();
            showStatus("Customer added.");
        } catch (IllegalArgumentException ex) {
            showAlert("Validation", ex.getMessage());
        }
    }

    @FXML
    private void handleUpdateCustomer(ActionEvent event) {
        if (editingCustomer == null) {
            showAlert("No selection", "Select a customer to update.");
            return;
        }
        try {
            CustomerModel updated = readFormToCustomer(true);
            // copy fields
            editingCustomer.setName(updated.getName());
            editingCustomer.setPhone(updated.getPhone());
            editingCustomer.setEmail(updated.getEmail());
            editingCustomer.setPoints(updated.getPoints());
            editingCustomer.setDob(updated.getDob());
            editingCustomer.setAddress(updated.getAddress());
            editingCustomer.setNotes(updated.getNotes());
            tblCustomers.refresh();
            showStatus("Customer updated.");
        } catch (IllegalArgumentException ex) {
            showAlert("Validation", ex.getMessage());
        }
    }

    @FXML
    private void handleDeleteCustomer(ActionEvent event) {
        CustomerModel sel = tblCustomers.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert("No selection", "Select a customer to delete.");
            return;
        }
        boolean conf = confirmDialog("Delete Customer", "Delete customer '" + sel.getName() + "'?");
        if (conf) {
            allCustomers.remove(sel);
            refreshTable();
            clearForm();
            showStatus("Customer deleted.");
        }
    }

    @FXML
    private void handleClearForm(ActionEvent event) {
        clearForm();
    }

    @FXML
    private void handleAddPoints(ActionEvent event) {
        CustomerModel sel = tblCustomers.getSelectionModel().getSelectedItem();
        if (sel == null) { showAlert("No selection", "Select a customer to add points."); return; }
        TextInputDialog d = new TextInputDialog("10");
        d.setTitle("Add Points");
        d.setHeaderText(null);
        d.setContentText("Points to add:");
        Optional<String> res = d.showAndWait();
        res.ifPresent(s -> {
            int p = parseIntSafe(s);
            sel.setPoints(sel.getPoints() + p);
            tblCustomers.refresh();
            showStatus("Added " + p + " points to " + sel.getName());
        });
    }

    @FXML
    private void handleRedeemPoints(ActionEvent event) {
        CustomerModel sel = tblCustomers.getSelectionModel().getSelectedItem();
        if (sel == null) { showAlert("No selection", "Select a customer to redeem points."); return; }
        TextInputDialog d = new TextInputDialog("10");
        d.setTitle("Redeem Points");
        d.setHeaderText(null);
        d.setContentText("Points to redeem:");
        Optional<String> res = d.showAndWait();
        res.ifPresent(s -> {
            int p = parseIntSafe(s);
            if (p > sel.getPoints()) { showAlert("Insufficient points", "Customer has only " + sel.getPoints() + " points."); return; }
            sel.setPoints(sel.getPoints() - p);
            tblCustomers.refresh();
            showStatus("Redeemed " + p + " points from " + sel.getName());
        });
    }

    // ----------------- Helpers -----------------

    private Node createPage(int pageIndex) {
        int fromIndex = pageIndex * ROWS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, allCustomers.size());
        currentPageItems.setAll(allCustomers.subList(fromIndex, toIndex));
        return tblCustomers;
    }

    private void updatePaginationWithList(List<CustomerModel> list) {
        allCustomers.setAll(list);
        int pageCount = (int) Math.ceil((double) allCustomers.size() / ROWS_PER_PAGE);
        pagination.setPageCount(Math.max(pageCount, 1));
        pagination.setCurrentPageIndex(0);
        createPage(0);
    }

    private void refreshTable() {
        updatePaginationWithList(new ArrayList<>(allCustomers));
    }

    private void seedSampleCustomers() {
        allCustomers.clear();
        allCustomers.add(new CustomerModel(nextId.getAndIncrement(), "Ramesh Kumar", "9876543210", "ramesh@example.com", 120, LocalDate.of(1990,1,15), "10, MG Road", "Regular customer"));
        allCustomers.add(new CustomerModel(nextId.getAndIncrement(), "Suresh", "9123456780", "suresh@example.com", 40, LocalDate.of(1985,5,20), "5, Park Street", ""));
        allCustomers.add(new CustomerModel(nextId.getAndIncrement(), "Meena", "9988776655", "meena@example.com", 200, LocalDate.of(1995,3,2), "12, Lake View", "VIP"));
        // add more if needed
    }

    private void loadCustomerToForm(CustomerModel c) {
        if (c == null) return;
        editingCustomer = c;
        txtName.setText(c.getName());
        txtPhone.setText(Optional.ofNullable(c.getPhone()).orElse(""));
        txtEmail.setText(Optional.ofNullable(c.getEmail()).orElse(""));
        txtPoints.setText(String.valueOf(c.getPoints()));
        dtpDob.setValue(c.getDob());
        txtAddress.setText(Optional.ofNullable(c.getAddress()).orElse(""));
        txtNotes.setText(Optional.ofNullable(c.getNotes()).orElse(""));
        showStatus("Loaded " + c.getName());
    }

    private void clearForm() {
        editingCustomer = null;
        txtName.clear();
        txtPhone.clear();
        txtEmail.clear();
        txtPoints.setText("0");
        dtpDob.setValue(null);
        txtAddress.clear();
        txtNotes.clear();
        tblCustomers.getSelectionModel().clearSelection();
        showStatus("Form cleared.");
    }

    private CustomerModel readFormToCustomer(boolean forUpdate) {
        String name = Optional.ofNullable(txtName.getText()).orElse("").trim();
        if (name.isEmpty()) throw new IllegalArgumentException("Name is required.");
        CustomerModel c = forUpdate && editingCustomer != null ? editingCustomer : new CustomerModel();
        c.setName(name);
        c.setPhone(Optional.ofNullable(txtPhone.getText()).orElse("").trim());
        c.setEmail(Optional.ofNullable(txtEmail.getText()).orElse("").trim());
        c.setPoints(parseIntSafe(txtPoints.getText()));
        c.setDob(dtpDob.getValue());
        c.setAddress(Optional.ofNullable(txtAddress.getText()).orElse("").trim());
        c.setNotes(Optional.ofNullable(txtNotes.getText()).orElse("").trim());
        return c;
    }

    private void showCustomerDetails(CustomerModel c) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Customer Details");
        a.setHeaderText(c.getName());
        String body = "Phone: " + Optional.ofNullable(c.getPhone()).orElse("") + "\n"
                + "Email: " + Optional.ofNullable(c.getEmail()).orElse("") + "\n"
                + "Points: " + c.getPoints() + "\n"
                + "DOB: " + Optional.ofNullable(c.getDob()).map(LocalDate::toString).orElse("") + "\n\n"
                + "Address:\n" + Optional.ofNullable(c.getAddress()).orElse("") + "\n\n"
                + "Notes:\n" + Optional.ofNullable(c.getNotes()).orElse("");
        a.setContentText(body);
        a.showAndWait();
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
        if (tblCustomers != null && tblCustomers.getScene() != null) return tblCustomers.getScene().getWindow();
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

    private int parseIntSafe(String s) {
        try { return s == null || s.trim().isEmpty() ? 0 : Integer.parseInt(s.trim()); }
        catch (NumberFormatException ex) { return 0; }
    }

    // ----------------- Inner model -----------------
    public static class CustomerModel {
        private int id;
        private String name;
        private String phone;
        private String email;
        private int points;
        private LocalDate dob;
        private String address;
        private String notes;

        public CustomerModel() {}

        public CustomerModel(int id, String name, String phone, String email, int points, LocalDate dob, String address, String notes) {
            this.id = id; this.name = name; this.phone = phone; this.email = email; this.points = points; this.dob = dob; this.address = address; this.notes = notes;
        }

        // getters / setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public int getPoints() { return points; }
        public void setPoints(int points) { this.points = points; }
        public LocalDate getDob() { return dob; }
        public void setDob(LocalDate dob) { this.dob = dob; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}
