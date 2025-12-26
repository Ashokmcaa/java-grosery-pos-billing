package grocerybill.models;

import java.time.LocalDate;

public class ProductBatch {
    private long id;
    private long productId;     // Foreign key to Product
    private String batchNo;
    private LocalDate expiryDate;
    private int qty;
    private LocalDate createdAt;

    // Default constructor
    public ProductBatch() {}

    // Parameterized constructor
    public ProductBatch(long id, long productId, String batchNo, LocalDate expiryDate, int qty, LocalDate createdAt) {
        this.id = id;
        this.productId = productId;
        this.batchNo = batchNo;
        this.expiryDate = expiryDate;
        this.qty = qty;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getProductId() {
        return productId;
    }

    public void setProductId(long productId) {
        this.productId = productId;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ProductBatch{" +
                "id=" + id +
                ", productId=" + productId +
                ", batchNo='" + batchNo + '\'' +
                ", expiryDate=" + expiryDate +
                ", qty=" + qty +
                ", createdAt=" + createdAt +
                '}';
    }
}
