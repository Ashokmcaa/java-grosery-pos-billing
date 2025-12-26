package grocerybill.dao;
import grocerybill.DBConnection;
import grocerybill.models.SalesReport;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {
    private Connection connection;

    public SalesDAO() {
        try {
            this.connection = DBConnection.getConnection();
            initializeDatabase();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize SalesDAO", e);
        }
    }

    private void initializeDatabase() {
        // Your table already exists, so we just need to make sure it has data
        insertSampleDataIfNeeded();
    }
    public boolean executeUpdate(String sql) {
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeUpdate(sql) > 0;
        } catch (SQLException e) {
            System.err.println("Error executing update: " + e.getMessage());
            return false;
        }
    }

    private void insertSampleDataIfNeeded() {
        if (getSalesCount() == 0) {
            System.out.println("Inserting sample sales data...");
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
                "ON CONFLICT (invoice_number) DO NOTHING",
                
                "INSERT INTO sales (invoice_number, total_amount, item_count, items_json, sale_date) VALUES " +
                "('2411160001', 420.75, 2, 'Oil|789012|1|ltr|180.75|180.75;Flour|890123|2|kg|120.00|240.00', CURRENT_DATE - INTERVAL '3 days') " +
                "ON CONFLICT (invoice_number) DO NOTHING"
            };

            try (Statement stmt = connection.createStatement()) {
                int insertedCount = 0;
                for (String sql : sampleData) {
                    try {
                        int rows = stmt.executeUpdate(sql);
                        if (rows > 0) insertedCount++;
                    } catch (SQLException e) {
                        System.out.println("Note inserting sample data: " + e.getMessage());
                    }
                }
                System.out.println("Sample data insertion completed. Inserted " + insertedCount + " records.");
            } catch (SQLException e) {
                System.err.println("Error inserting sample data: " + e.getMessage());
            }
        } else {
            System.out.println("Sales table already has data. Count: " + getSalesCount());
        }
    }

    public boolean saveSale(String invoiceNumber, double totalAmount, int itemCount, String itemsJson) {
        String sql = "INSERT INTO sales (invoice_number, total_amount, item_count, items_json) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, invoiceNumber);
            stmt.setDouble(2, totalAmount);
            stmt.setInt(3, itemCount);
            stmt.setString(4, itemsJson);
            
            int rowsAffected = stmt.executeUpdate();
            System.out.println("Sale saved to database: " + invoiceNumber + ", Amount: " + totalAmount);
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error saving sale: " + e.getMessage());
            // Try with alternative invoice number
            String altInvoiceNumber = invoiceNumber + "_" + System.currentTimeMillis();
            return saveSaleWithRetry(altInvoiceNumber, totalAmount, itemCount, itemsJson);
        }
    }

    private boolean saveSaleWithRetry(String invoiceNumber, double totalAmount, int itemCount, String itemsJson) {
        String sql = "INSERT INTO sales (invoice_number, total_amount, item_count, items_json) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, invoiceNumber);
            stmt.setDouble(2, totalAmount);
            stmt.setInt(3, itemCount);
            stmt.setString(4, itemsJson);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving sale with retry: " + e.getMessage());
            return false;
        }
    }

    public List<SalesReport> getSalesByDate(LocalDate date) {
        List<SalesReport> sales = new ArrayList<>();
        System.out.println("Getting sales for date: " + date);
        
        String sql = "SELECT id, invoice_number, sale_date, total_amount, item_count " +
                     "FROM sales WHERE DATE(sale_date) = ? ORDER BY sale_date DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                SalesReport report = extractSalesReport(rs);
                sales.add(report);
                System.out.println("Found sale: " + report.getInvoiceNumber() + " - " + report.getTotalAmount());
            }
            
            System.out.println("Total sales found for " + date + ": " + sales.size());
        } catch (SQLException e) {
            System.err.println("Error getting sales by date: " + e.getMessage());
            e.printStackTrace();
        }
        return sales;
    }

    public List<SalesReport> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        List<SalesReport> sales = new ArrayList<>();
        System.out.println("Getting sales from " + startDate + " to " + endDate);
        
        String sql = "SELECT id, invoice_number, sale_date, total_amount, item_count " +
                     "FROM sales WHERE DATE(sale_date) BETWEEN ? AND ? ORDER BY sale_date DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                SalesReport report = extractSalesReport(rs);
                sales.add(report);
            }
            
            System.out.println("Total sales found in range: " + sales.size());
        } catch (SQLException e) {
            System.err.println("Error getting sales by date range: " + e.getMessage());
            e.printStackTrace();
        }
        return sales;
    }

    public List<SalesReport> getSalesByDateTimeRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        List<SalesReport> sales = new ArrayList<>();
        System.out.println("Getting sales from " + startDateTime + " to " + endDateTime);
        
        String sql = "SELECT id, invoice_number, sale_date, total_amount, item_count " +
                     "FROM sales WHERE sale_date BETWEEN ? AND ? ORDER BY sale_date DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(startDateTime));
            stmt.setTimestamp(2, Timestamp.valueOf(endDateTime));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                SalesReport report = extractSalesReport(rs);
                sales.add(report);
            }
            
            System.out.println("Total sales found in datetime range: " + sales.size());
        } catch (SQLException e) {
            System.err.println("Error getting sales by datetime range: " + e.getMessage());
            e.printStackTrace();
        }
        return sales;
    }

    public List<SalesReport> getAllSales() {
        List<SalesReport> sales = new ArrayList<>();
        String sql = "SELECT id, invoice_number, sale_date, total_amount, item_count FROM sales ORDER BY sale_date DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                sales.add(extractSalesReport(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all sales: " + e.getMessage());
            e.printStackTrace();
        }
        return sales;
    }

    private SalesReport extractSalesReport(ResultSet rs) throws SQLException {
        SalesReport report = new SalesReport();
        report.setId(rs.getInt("id"));
        report.setInvoiceNumber(rs.getString("invoice_number"));
        
        Timestamp saleTimestamp = rs.getTimestamp("sale_date");
        if (saleTimestamp != null) {
            report.setSaleDate(saleTimestamp.toLocalDateTime());
        } else {
            report.setSaleDate(LocalDateTime.now());
        }
        
        report.setTotalAmount(rs.getDouble("total_amount"));
        report.setItemCount(rs.getInt("item_count"));
        return report;
    }

    public double getTotalSalesByDate(LocalDate date) {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) as total FROM sales WHERE DATE(sale_date) = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error getting total sales by date: " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }

    // Method to check if sales table has any data
    public boolean hasSalesData() {
        return getSalesCount() > 0;
    }

    // Method to get sales count
    public int getSalesCount() {
        String sql = "SELECT COUNT(*) as count FROM sales";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            System.err.println("Error getting sales count: " + e.getMessage());
        }
        return 0;
    }

    // Method to test database connection and table access
    public void testConnection() {
        System.out.println("Testing database connection...");
        try {
            int count = getSalesCount();
            System.out.println("Database connection successful. Sales count: " + count);
            
            // Test a simple query
            String sql = "SELECT invoice_number FROM sales LIMIT 1";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    System.out.println("Sample invoice: " + rs.getString("invoice_number"));
                } else {
                    System.out.println("No sales data found");
                }
            }
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}