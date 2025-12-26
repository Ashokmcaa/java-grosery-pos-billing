package grocerybill.dao;

import grocerybill.DBConnection;
import grocerybill.models.SaleItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleItemDAO implements GenericDAO<SaleItem> {

    @Override
    public void save(SaleItem item) throws SQLException {
        String sql = "INSERT INTO sale_items (sale_id, product_id, batch_id, qty, unit_price, item_discount, gst_rate) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, item.getSaleId());
            ps.setLong(2, item.getProductId());
            ps.setLong(3, item.getBatchId());
            ps.setInt(4, item.getQty());
            ps.setDouble(5, item.getUnitPrice());
            ps.setDouble(6, item.getItemDiscount());
            ps.setDouble(7, item.getGstRate());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                item.setId(rs.getLong(1));
            }
        }
    }

    @Override
    public void update(SaleItem item) throws SQLException {
        String sql = "UPDATE sale_items SET sale_id=?, product_id=?, batch_id=?, qty=?, unit_price=?, item_discount=?, gst_rate=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, item.getSaleId());
            ps.setLong(2, item.getProductId());
            ps.setLong(3, item.getBatchId());
            ps.setInt(4, item.getQty());
            ps.setDouble(5, item.getUnitPrice());
            ps.setDouble(6, item.getItemDiscount());
            ps.setDouble(7, item.getGstRate());
            ps.setLong(8, item.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM sale_items WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public SaleItem getById(long id) throws SQLException {
        String sql = "SELECT * FROM sale_items WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                SaleItem item = new SaleItem();
                item.setId(rs.getLong("id"));
                item.setSaleId(rs.getLong("sale_id"));
                item.setProductId(rs.getLong("product_id"));
                item.setBatchId(rs.getLong("batch_id"));
                item.setQty(rs.getInt("qty"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setItemDiscount(rs.getDouble("item_discount"));
                item.setGstRate(rs.getDouble("gst_rate"));
                return item;
            }
        }
        return null;
    }

    @Override
    public List<SaleItem> getAll() throws SQLException {
        List<SaleItem> items = new ArrayList<>();
        String sql = "SELECT * FROM sale_items ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SaleItem item = new SaleItem();
                item.setId(rs.getLong("id"));
                item.setSaleId(rs.getLong("sale_id"));
                item.setProductId(rs.getLong("product_id"));
                item.setBatchId(rs.getLong("batch_id"));
                item.setQty(rs.getInt("qty"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setItemDiscount(rs.getDouble("item_discount"));
                item.setGstRate(rs.getDouble("gst_rate"));
                items.add(item);
            }
        }
        return items;
    }
}
