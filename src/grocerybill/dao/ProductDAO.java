package grocerybill.dao;

import grocerybill.models.Product;
import grocerybill.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("sku"),
                    rs.getString("barcode"),
                    rs.getString("unit"),
                    rs.getString("hsn_code"),
                    rs.getDouble("mrp"),
                    rs.getDouble("purchase_price"),
                    rs.getDouble("sale_price"),
                    rs.getDouble("gst_rate"),
                    rs.getBoolean("igst_applicable"),
                    rs.getInt("reorder_level"),
                    rs.getDouble("quantity"), // Changed to getDouble
                    rs.getTimestamp("created_at").toLocalDateTime(),
                    rs.getTimestamp("updated_at").toLocalDateTime()
                );
                products.add(product);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching products: " + e.getMessage());
            e.printStackTrace();
        }
        return products;
    }
    
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products (name, sku, barcode, unit, hsn_code, mrp, purchase_price, " +
                    "sale_price, gst_rate, igst_applicable, reorder_level, quantity) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getSku());
            pstmt.setString(3, product.getBarcode());
            pstmt.setString(4, product.getUnit());
            pstmt.setString(5, product.getHsnCode());
            pstmt.setDouble(6, product.getMrp());
            pstmt.setDouble(7, product.getPurchasePrice());
            pstmt.setDouble(8, product.getSalePrice());
            pstmt.setDouble(9, product.getGstRate());
            pstmt.setBoolean(10, product.isIgstApplicable());
            pstmt.setInt(11, product.getReorderLevel());
            pstmt.setDouble(12, product.getQuantity()); // Changed to setDouble
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding product: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET name=?, sku=?, barcode=?, unit=?, hsn_code=?, " +
                    "mrp=?, purchase_price=?, sale_price=?, gst_rate=?, igst_applicable=?, " +
                    "reorder_level=?, quantity=?, updated_at=now() WHERE id=?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getSku());
            pstmt.setString(3, product.getBarcode());
            pstmt.setString(4, product.getUnit());
            pstmt.setString(5, product.getHsnCode());
            pstmt.setDouble(6, product.getMrp());
            pstmt.setDouble(7, product.getPurchasePrice());
            pstmt.setDouble(8, product.getSalePrice());
            pstmt.setDouble(9, product.getGstRate());
            pstmt.setBoolean(10, product.isIgstApplicable());
            pstmt.setInt(11, product.getReorderLevel());
            pstmt.setDouble(12, product.getQuantity()); // Changed to setDouble
            pstmt.setInt(13, product.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public Product getProductByBarcode(String barcode) {
        String sql = "SELECT * FROM products WHERE barcode = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, barcode);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("sku"),
                    rs.getString("barcode"),
                    rs.getString("unit"),
                    rs.getString("hsn_code"),
                    rs.getDouble("mrp"),
                    rs.getDouble("purchase_price"),
                    rs.getDouble("sale_price"),
                    rs.getDouble("gst_rate"),
                    rs.getBoolean("igst_applicable"),
                    rs.getInt("reorder_level"),
                    rs.getDouble("quantity"), // Changed to getDouble
                    rs.getTimestamp("created_at").toLocalDateTime(),
                    rs.getTimestamp("updated_at").toLocalDateTime()
                );
            }
        } catch (SQLException e) {
            System.err.println("Error fetching product by barcode: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean isBarcodeExists(String barcode) {
        String sql = "SELECT COUNT(*) FROM products WHERE barcode = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, barcode);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking barcode: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean isBarcodeExists(String barcode, int excludeProductId) {
        String sql = "SELECT COUNT(*) FROM products WHERE barcode = ? AND id != ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, barcode);
            pstmt.setInt(2, excludeProductId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking barcode: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}