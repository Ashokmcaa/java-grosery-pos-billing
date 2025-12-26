package grocerybill.services;

import grocerybill.dao.SaleDAO;
import grocerybill.dao.SaleItemDAO;
import grocerybill.dao.StockLedgerDAO;
import grocerybill.models.Sale;
import grocerybill.models.SaleItem;
import grocerybill.models.StockLedger;
import grocerybill.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class SaleService {

    private SaleDAO saleDAO = new SaleDAO();
    private SaleItemDAO saleItemDAO = new SaleItemDAO();
    private StockLedgerDAO stockLedgerDAO = new StockLedgerDAO();

    /**
     * Create sale invoice with items and update stock ledger
     */
    public void createSale(Sale sale, List<SaleItem> items, long currentUserId) throws SQLException {
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // begin transaction

            // 1️⃣ Save sale
            sale.setCreatedAt(LocalDateTime.now());
            saleDAO.save(sale);

            // 2️⃣ Save sale items & update stock ledger
            for (SaleItem item : items) {
                item.setSaleId(sale.getId());
                saleItemDAO.save(item);

                // 3️⃣ Update stock ledger (reduce stock)
                StockLedger ledger = new StockLedger();
                ledger.setProductId(item.getProductId());
                ledger.setBatchId(item.getBatchId());
                ledger.setChangeQty(-item.getQty()); // negative for sale
                ledger.setReferenceType("sale");
                ledger.setReferenceId(sale.getId());
                ledger.setCreatedBy(currentUserId);
                ledger.setCreatedAt(LocalDateTime.now());
                stockLedgerDAO.save(ledger);
            }

            conn.commit(); // commit transaction
            System.out.println("Sale invoice created successfully with stock updated!");

        } catch (SQLException ex) {
            if (conn != null) {
                conn.rollback(); // rollback transaction on error
            }
            throw ex;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true); // reset autocommit
            }
        }
    }
}
