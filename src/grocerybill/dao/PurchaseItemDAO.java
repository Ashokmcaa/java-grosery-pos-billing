package grocerybill.dao;

import grocerybill.models.PurchaseItem;
import grocerybill.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseItemDAO {

    private Connection conn;

    public PurchaseItemDAO() throws SQLException {
        conn = DBConnection.getConnection();
    }

    /**
     * Save PurchaseItem
     */
    public void save(PurchaseItem item) throws SQLException {
        String sql = "INSERT INTO purchase_items (purchase_id, product_id, batch_id, qty, cost_price, gst_rate) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, item.getPurchaseId());
            ps.setLong(2, item.getProductId());

            if (item.getBatchId() != null) {
                ps.setLong(3, item.getBatchId());
            } else {
                ps.setNull(3, Types.BIGINT);
            }

            ps.setInt(4, item.getQty());
            ps.setDouble(5, item.getCostPrice());
            ps.setDouble(6, item.getGstRate());

            ps.executeUpdate();

            // Get generated ID
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    item.setId(rs.getLong(1));
                }
            }
        }
    }

    /**
     * Fetch all PurchaseItems for a Purchase
     */
    public List<PurchaseItem> getByPurchaseId(Long purchaseId) throws SQLException {
        List<PurchaseItem> list = new ArrayList<>();
        String sql = "SELECT * FROM purchase_items WHERE purchase_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, purchaseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PurchaseItem item = new PurchaseItem();
                    item.setId(rs.getLong("id"));
                    item.setPurchaseId(rs.getLong("purchase_id"));
                    item.setProductId(rs.getLong("product_id"));

                    Object batchObj = rs.getObject("batch_id");
                    item.setBatchId(batchObj != null ? rs.getLong("batch_id") : null);

                    item.setQty(rs.getInt("qty"));
                    item.setCostPrice(rs.getDouble("cost_price"));
                    item.setGstRate(rs.getDouble("gst_rate"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    /**
     * Update PurchaseItem
     */
    public void update(PurchaseItem item) throws SQLException {
        String sql = "UPDATE purchase_items SET product_id=?, batch_id=?, qty=?, cost_price=?, gst_rate=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, item.getProductId());

            if (item.getBatchId() != null) {
                ps.setLong(2, item.getBatchId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }

            ps.setInt(3, item.getQty());
            ps.setDouble(4, item.getCostPrice());
            ps.setDouble(5, item.getGstRate());
            ps.setLong(6, item.getId());

            ps.executeUpdate();
        }
    }

    /**
     * Delete PurchaseItem
     */
    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM purchase_items WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}
