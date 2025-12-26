package grocerybill.ui.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import javafx.scene.Node;

import java.net.URL;
import java.text.DecimalFormat;
import java.util.*;

/**
 * DashboardController.java
 * - Dashboard UI handling
 * - Shows totals, recent sales table, simple charts
 * - Replace mock data methods with real DB/service calls (marked TODO)
 */
public class DashboardController implements Initializable {

    // Top summary labels
    @FXML private Label lblTotalSalesToday;
    @FXML private Label lblTotalOrdersToday;
    @FXML private Label lblTotalItemsSold;
    @FXML private Label lblRevenueThisMonth;

    // Recent sales table
    @FXML private TableView<SaleRow> tblRecentSales;
    @FXML private TableColumn<SaleRow, String> colInvoice;
    @FXML private TableColumn<SaleRow, String> colDate;
    @FXML private TableColumn<SaleRow, String> colCustomer;
    @FXML private TableColumn<SaleRow, Double> colTotal;

    // Charts
    @FXML private PieChart pieCategorySales;
    @FXML private BarChart<String, Number> barDailySales;
    @FXML private CategoryAxis barCategoryAxis;
    @FXML private NumberAxis barNumberAxis;

    // Buttons / controls
    @FXML private Button btnRefresh;
    @FXML private Button btnOpenSales;
    @FXML private Button btnOpenProducts;
    @FXML private Button btnLogout;

    private final DecimalFormat df = new DecimalFormat("#0.00");
    private final ObservableList<SaleRow> recentSalesData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Setup table columns
        colInvoice.setCellValueFactory(new PropertyValueFactory<>("invoiceNo"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        tblRecentSales.setItems(recentSalesData);

        // Configure charts (optional axis labels)
        barCategoryAxis.setLabel("Day");
        barNumberAxis.setLabel("Revenue");

        // Load initial data
        loadDashboardData();
    }

    /**
     * Load/refresh all dashboard data: summary labels, recent sales table, charts.
     * Replace mock methods with DB/service calls as needed.
     */
    @FXML
    private void loadDashboardData() {
        // Summary
        Map<String, Object> summary = fetchSummaryMetrics();
        lblTotalSalesToday.setText("₹ " + df.format((Double) summary.get("salesToday")));
        lblTotalOrdersToday.setText(String.valueOf(summary.get("ordersToday")));
        lblTotalItemsSold.setText(String.valueOf(summary.get("itemsSold")));
        lblRevenueThisMonth.setText("₹ " + df.format((Double) summary.get("revenueMonth")));

        // Recent sales
        recentSalesData.clear();
        recentSalesData.addAll(fetchRecentSales());

        // Pie chart: category sales distribution
        pieCategorySales.setData(fetchCategorySalesPieData());

        // Bar chart: last 7 days revenue
        barDailySales.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue");
        Map<String, Double> last7 = fetchLast7DaysRevenue();
        for (Map.Entry<String, Double> e : last7.entrySet()) {
            series.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
        }
        barDailySales.getData().add(series);
    }

    // ---------- Event handlers (navigation / actions) ----------

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadDashboardData();
    }

    @FXML
    private void handleOpenSales(ActionEvent event) {
        // TODO: Implement navigation to Sales view
        System.out.println("Open Sales clicked");
        // Example: open new Stage or change main scene
    }

    @FXML
    private void handleOpenProducts(ActionEvent event) {
        // TODO: Implement navigation to Products view
        System.out.println("Open Products clicked");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        // Simple close current window - adjust for your auth/navigation flow
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
        System.out.println("Logged out (window closed).");
    }

    // ---------- Mock / helper data methods ----------
    // Replace these with real DB queries or service calls.

    /**
     * Fetches summary metrics (mock).
     * @return map with keys: salesToday(Double), ordersToday(Integer), itemsSold(Integer), revenueMonth(Double)
     */
    private Map<String, Object> fetchSummaryMetrics() {
        Map<String, Object> m = new HashMap<>();
        // Mock values
        m.put("salesToday", 1250.75);
        m.put("ordersToday", 18);
        m.put("itemsSold", 42);
        m.put("revenueMonth", 45230.50);
        // TODO: replace with real queries
        return m;
    }

    /**
     * Fetch recent sales rows (mock).
     */
    private List<SaleRow> fetchRecentSales() {
        List<SaleRow> list = new ArrayList<>();
        // Mock rows (in real app, read last N sales from DB)
        list.add(new SaleRow("INV-1001", "2025-11-14 10:12", "Walk-in", 250.00));
        list.add(new SaleRow("INV-1002", "2025-11-14 11:05", "Ramesh", 420.50));
        list.add(new SaleRow("INV-1003", "2025-11-14 13:30", "Suresh", 180.25));
        list.add(new SaleRow("INV-1004", "2025-11-14 15:00", "Walk-in", 399.99));
        // TODO: query DB for recent sales
        return list;
    }

    /**
     * Mock category sales data for PieChart.
     */
    private ObservableList<PieChart.Data> fetchCategorySalesPieData() {
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        // Mock distribution
        pieData.add(new PieChart.Data("Dairy", 1200));
        pieData.add(new PieChart.Data("Bakery", 800));
        pieData.add(new PieChart.Data("Produce", 1500));
        pieData.add(new PieChart.Data("Staples", 700));
        // TODO: aggregate category totals from sales DB
        return pieData;
    }

    /**
     * Mock last 7 days revenue (key = day label).
     */
    private Map<String, Double> fetchLast7DaysRevenue() {
        Map<String, Double> m = new LinkedHashMap<>();
        // Use ordered map to keep days sequence
        // Mock last 7 days labels (Mon, Tue, ...)
        m.put("09 Nov", 3200.0);
        m.put("10 Nov", 2800.0);
        m.put("11 Nov", 3500.0);
        m.put("12 Nov", 4000.0);
        m.put("13 Nov", 2700.0);
        m.put("14 Nov", 5200.0);
        m.put("15 Nov", 4500.0);
        // TODO: compute real last-7-days revenue
        return m;
    }

    // ---------- Helper inner class for table row ----------
    public static class SaleRow {
        private final String invoiceNo;
        private final String date;
        private final String customerName;
        private final Double total;

        public SaleRow(String invoiceNo, String date, String customerName, Double total) {
            this.invoiceNo = invoiceNo;
            this.date = date;
            this.customerName = customerName;
            this.total = total;
        }

        public String getInvoiceNo() { return invoiceNo; }
        public String getDate() { return date; }
        public String getCustomerName() { return customerName; }
        public Double getTotal() { return total; }
    }
}
