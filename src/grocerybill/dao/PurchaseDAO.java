package grocerybill.dao;

import grocerybill.DBConnection;
import grocerybill.models.Purchase;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PurchaseDAO {

    // Save new purchase
    public void save(Purchase purchase) throws SQLException {
        String sql = "INSERT INTO purchases (supplier_id, invoice_no, purchase_date, total_amount, created_by, created_at) VALUES (?,?,?,?,?,?) RETURNING id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, purchase.getSupplierId());
            ps.setString(2, purchase.getInvoiceNo());
            ps.setDate(3, Date.valueOf(purchase.getPurchaseDate()));
            ps.setDouble(4, purchase.getTotalAmount());
            ps.setLong(5, purchase.getCreatedBy());
            ps.setTimestamp(6, Timestamp.valueOf(java.time.LocalDateTime.now()));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                purchase.setId(rs.getLong(1));  // Set generated ID back to object
            }
        }
    }

    // Get purchase by ID
    public Purchase getById(long id) {
        String sql = "SELECT * FROM purchases WHERE id = ?";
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

    // Get all purchases
    public List<Purchase> getAll() {
        List<Purchase> purchases = new ArrayList<>();
        String sql = "SELECT * FROM purchases ORDER BY purchase_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                purchases.add(mapRow(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return purchases;
    }

    // Update purchase
    public void update(Purchase purchase) throws SQLException {
        String sql = "UPDATE purchases SET supplier_id=?, invoice_no=?, purchase_date=?, total_amount=?, created_by=?, created_at=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, purchase.getSupplierId());
            ps.setString(2, purchase.getInvoiceNo());
            ps.setDate(3, Date.valueOf(purchase.getPurchaseDate()));
            ps.setDouble(4, purchase.getTotalAmount());
            ps.setLong(5, purchase.getCreatedBy());
            ps.setTimestamp(6, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(7, purchase.getId());

            ps.executeUpdate();
        }
    }

    // Delete purchase
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM purchases WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    // Helper: map ResultSet row to Purchase object
    private Purchase mapRow(ResultSet rs) throws SQLException {
        Purchase p = new Purchase();
        p.setId(rs.getLong("id"));
        p.setSupplierId(rs.getLong("supplier_id"));
        p.setInvoiceNo(rs.getString("invoice_no"));
        p.setPurchaseDate(rs.getDate("purchase_date").toLocalDate());
        p.setTotalAmount(rs.getDouble("total_amount"));
        p.setCreatedBy(rs.getLong("created_by"));
        p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return p;
    }
}
