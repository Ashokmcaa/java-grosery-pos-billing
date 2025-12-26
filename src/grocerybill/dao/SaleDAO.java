package grocerybill.dao;

import grocerybill.DBConnection;
import grocerybill.models.Sale;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    // Save new sale
    public void save(Sale sale) throws SQLException {
        String sql = "INSERT INTO sales (invoice_no, customer_id, total_amount, tax_amount, discount_amount, paid_amount, payment_method, created_by, created_at) " +
                     "VALUES (?,?,?,?,?,?,?,?,?) RETURNING id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sale.getInvoiceNo());
            ps.setLong(2, sale.getCustomerId());
            ps.setDouble(3, sale.getTotalAmount());
            ps.setDouble(4, sale.getTaxAmount());
            ps.setDouble(5, sale.getDiscountAmount());
            ps.setDouble(6, sale.getPaidAmount());
            ps.setString(7, sale.getPaymentMethod());
            ps.setLong(8, sale.getCreatedBy());
            ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                sale.setId(rs.getLong(1)); // Set generated ID
            }
        }
    }

    // Get sale by ID
    public Sale getById(long id) {
        String sql = "SELECT * FROM sales WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get all sales
    public List<Sale> getAll() {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                sales.add(mapRow(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sales;
    }

    // Update sale
    public void update(Sale sale) throws SQLException {
        String sql = "UPDATE sales SET invoice_no=?, customer_id=?, total_amount=?, tax_amount=?, discount_amount=?, paid_amount=?, payment_method=?, created_by=?, created_at=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sale.getInvoiceNo());
            ps.setLong(2, sale.getCustomerId());
            ps.setDouble(3, sale.getTotalAmount());
            ps.setDouble(4, sale.getTaxAmount());
            ps.setDouble(5, sale.getDiscountAmount());
            ps.setDouble(6, sale.getPaidAmount());
            ps.setString(7, sale.getPaymentMethod());
            ps.setLong(8, sale.getCreatedBy());
            ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            ps.setLong(10, sale.getId());

            ps.executeUpdate();
        }
    }

    // Delete sale
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM sales WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    // Helper method to map ResultSet to Sale object
    private Sale mapRow(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setId(rs.getLong("id"));
        sale.setInvoiceNo(rs.getString("invoice_no"));
        sale.setCustomerId(rs.getLong("customer_id"));
        sale.setTotalAmount(rs.getDouble("total_amount"));
        sale.setTaxAmount(rs.getDouble("tax_amount"));
        sale.setDiscountAmount(rs.getDouble("discount_amount"));
        sale.setPaidAmount(rs.getDouble("paid_amount"));
        sale.setPaymentMethod(rs.getString("payment_method"));
        sale.setCreatedBy(rs.getLong("created_by"));
        sale.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return sale;
    }
}
