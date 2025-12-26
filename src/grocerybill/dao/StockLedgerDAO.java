package grocerybill.dao;

import grocerybill.DBConnection;
import grocerybill.models.StockLedger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class StockLedgerDAO {

    public void save(StockLedger ledger) throws SQLException {
        String sql = "INSERT INTO stock_ledger (product_id, batch_id, change_qty, reference_type, reference_id, created_by, created_at) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, ledger.getProductId());
            ps.setLong(2, ledger.getBatchId());
            ps.setInt(3, ledger.getChangeQty());
            ps.setString(4, ledger.getReferenceType());
            ps.setLong(5, ledger.getReferenceId());
            ps.setLong(6, ledger.getCreatedBy());
            ps.setTimestamp(7, java.sql.Timestamp.valueOf(ledger.getCreatedAt()));

            ps.executeUpdate();
        }
    }
}
