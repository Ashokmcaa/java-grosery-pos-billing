package grocerybill.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * DashboardController.java
 * Controller for dashboard.fxml (main dashboard)
 *
 * - Populates summary cards, charts and recent sales table
 * - Uses mock data methods (replace with DB/DAO calls as needed)
 */
public class DashboardController implements Initializable {

    // Summary labels (match dashboard.fxml)
    @FXML private Label lblTotalProducts;
    @FXML private Label lblTotalCustomers;
    @FXML private Label lblTodaySales;
    @FXML private Label lblTotalRevenue;

    // Charts
    @FXML private BarChart<String, Number> chartSales;
    @FXML private PieChart chartCategories;

    // Recent sales table + columns
    @FXML private TableView<RecentSale> tblRecentSales;
    @FXML private TableColumn<RecentSale, String> colInvoice;
    @FXML private TableColumn<RecentSale, String> colCustomer;
    @FXML private TableColumn<RecentSale, Double> colAmount;
    @FXML private TableColumn<RecentSale, String> colDate;

    // Left navigation buttons (optional hooks)
    @FXML private Button btnDashboard;
    @FXML private Button btnBilling;
    @FXML private Button btnProducts;
    @FXML private Button btnCustomers;
    @FXML private Button btnPurchases;
    @FXML private Button btnSales;
    @FXML private Button btnLogout;

    private final DecimalFormat moneyFmt = new DecimalFormat("#0.00");
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Data backing lists
    private final ObservableList<RecentSale> recentSales = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Table column bindings
        colInvoice.setCellValueFactory(new PropertyValueFactory<>("invoiceNo"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customer"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateTime"));

        tblRecentSales.setItems(recentSales);

        // initialize charts (clear existing)
        chartSales.getData().clear();
        chartCategories.getData().clear();

        // Load initial dashboard data
        loadDashboardData();
    }

    /**
     * Load everything on dashboard: labels, charts, recent sales table.
     * Replace mock calls with real DB calls where appropriate.
     */
    @FXML
    public void loadDashboardData() {
        // Fetch summary metrics (mock)
        Map<String, Object> summary = fetchSummaryMetrics();
        double todaySales = (Double) summary.getOrDefault("todaySales", 0.0);
        int totalProducts = (Integer) summary.getOrDefault("totalProducts", 0);
        int totalCustomers = (Integer) summary.getOrDefault("totalCustomers", 0);
        double totalRevenue = (Double) summary.getOrDefault("totalRevenue", 0.0);

        lblTotalProducts.setText(String.valueOf(totalProducts));
        lblTotalCustomers.setText(String.valueOf(totalCustomers));
        lblTodaySales.setText("₹ " + moneyFmt.format(todaySales));
        lblTotalRevenue.setText("₹ " + moneyFmt.format(totalRevenue));

        // Recent sales
        recentSales.clear();
        recentSales.addAll(fetchRecentSales());

        // Sales bar chart (monthly or last N months)
        chartSales.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Sales");
        Map<String, Double> monthly = fetchMonthlySales();
        for (Map.Entry<String, Double> e : monthly.entrySet()) {
            series.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
        }
        chartSales.getData().add(series);

        // Categories pie chart
        chartCategories.getData().clear();
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        Map<String, Double> categories = fetchCategorySales();
        for (Map.Entry<String, Double> e : categories.entrySet()) {
            pieData.add(new PieChart.Data(e.getKey(), e.getValue()));
        }
        chartCategories.setData(pieData);
    }

    // -------------------------
    // Navigation button handlers
    // (these are stubs — wire to your navigation logic)
    // -------------------------
    @FXML
    private void handleOpenDashboard(ActionEvent event) {
        // already on dashboard; optionally refresh
        loadDashboardData();
    }

    @FXML
    private void handleOpenBilling(ActionEvent event) {
        System.out.println("Navigate to Billing / POS screen (implement navigation)");
    }

    @FXML
    private void handleOpenProducts(ActionEvent event) {
        System.out.println("Navigate to Products screen (implement navigation)");
    }

    @FXML
    private void handleOpenCustomers(ActionEvent event) {
        System.out.println("Navigate to Customers screen (implement navigation)");
    }

    @FXML
    private void handleOpenPurchases(ActionEvent event) {
        System.out.println("Navigate to Purchases screen (implement navigation)");
    }

    @FXML
    private void handleOpenSales(ActionEvent event) {
        System.out.println("Navigate to Sales screen (implement navigation)");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        System.out.println("Logout clicked (implement logout flow)");
    }

    // -------------------------
    // MOCK DATA / Replace with real DB calls
    // -------------------------

    /**
     * Mock summary metrics. Replace with a DAO query.
     */
    private Map<String, Object> fetchSummaryMetrics() {
        Map<String, Object> m = new HashMap<>();
        m.put("todaySales", 5230.75);
        m.put("totalProducts", 1420);
        m.put("totalCustomers", 860);
        m.put("totalRevenue", 452300.50);
        return m;
    }

    /**
     * Mock recent sales (latest N). Replace with DB select.
     */
    private List<RecentSale> fetchRecentSales() {
        List<RecentSale> list = new ArrayList<>();
        list.add(new RecentSale("INV-20251115-001", "Ramesh", 250.00, LocalDateTime.now().minusHours(1)));
        list.add(new RecentSale("INV-20251115-002", "Meena", 399.50, LocalDateTime.now().minusHours(2)));
        list.add(new RecentSale("INV-20251115-003", "Walk-in", 120.00, LocalDateTime.now().minusHours(3)));
        list.add(new RecentSale("INV-20251114-099", "Suresh", 760.25, LocalDateTime.now().minusDays(1)));
        return list;
    }

    /**
     * Mock monthly sales for bar chart (key = month label).
     * Replace with aggregation query grouped by month.
     */
    private Map<String, Double> fetchMonthlySales() {
        LinkedHashMap<String, Double> m = new LinkedHashMap<>();
        m.put("May", 42000.0);
        m.put("Jun", 38500.0);
        m.put("Jul", 49500.0);
        m.put("Aug", 51200.0);
        m.put("Sep", 47800.0);
        m.put("Oct", 53000.0);
        m.put("Nov", 45230.5);
        return m;
    }

    /**
     * Mock category sales distribution (for pie chart).
     */
    private Map<String, Double> fetchCategorySales() {
        Map<String, Double> m = new LinkedHashMap<>();
        m.put("Dairy", 12500.0);
        m.put("Bakery", 8200.0);
        m.put("Produce", 18800.0);
        m.put("Staples", 9100.0);
        m.put("Beverages", 5200.0);
        return m;
    }

    // -------------------------
    // Helper classes
    // -------------------------
    public static class RecentSale {
        private final String invoiceNo;
        private final String customer;
        private final double amount;
        private final LocalDateTime dateTime;

        public RecentSale(String invoiceNo, String customer, double amount, LocalDateTime dateTime) {
            this.invoiceNo = invoiceNo;
            this.customer = customer;
            this.amount = amount;
            this.dateTime = dateTime;
        }

        public String getInvoiceNo() { return invoiceNo; }
        public String getCustomer() { return customer; }
        public Double getAmount() { return amount; }
        public String getDateTime() { return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")); }
    }
}
