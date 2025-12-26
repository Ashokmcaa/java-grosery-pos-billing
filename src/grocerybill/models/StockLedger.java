package grocerybill.models;

import java.time.LocalDateTime;

public class StockLedger {
    private long id;
    private long productId;     // Foreign key to Product
    private long batchId;       // Foreign key to ProductBatch
    private int changeQty;      // Positive or negative
    private String referenceType; // 'purchase', 'sale', 'adjust'
    private long referenceId;     // Purchase or Sale ID
    private long createdBy;       // User ID
    private LocalDateTime createdAt;

    
    
    // Default constructor
    public StockLedger() {}

    // Parameterized constructor
    public StockLedger(long id, long productId, long batchId, int changeQty, String referenceType,
                       long referenceId, long createdBy, LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.batchId = batchId;
        this.changeQty = changeQty;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.createdBy = createdBy;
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

    public long getBatchId() {
        return batchId;
    }

//    public void setBatchId(long batchId) {
//        this.batchId = batchId;
//    }
    public void setBatchId(Long batchId) { this.batchId = batchId; }


    public int getChangeQty() {
        return changeQty;
    }

    public void setChangeQty(int changeQty) {
        this.changeQty = changeQty;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public long getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(long referenceId) {
        this.referenceId = referenceId;
    }

    public long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(long createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "StockLedger{" +
                "id=" + id +
                ", productId=" + productId +
                ", batchId=" + batchId +
                ", changeQty=" + changeQty +
                ", referenceType='" + referenceType + '\'' +
                ", referenceId=" + referenceId +
                ", createdBy=" + createdBy +
                ", createdAt=" + createdAt +
                '}';
    }
}
