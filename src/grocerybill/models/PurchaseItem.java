package grocerybill.models;

public class PurchaseItem {
    private Long id;
    private Long purchaseId;
    private Long productId;
    private Long batchId;    // nullable batch support
    private Integer qty;
    private Double costPrice;
    private Double gstRate;

    // Constructors
    public PurchaseItem() {}

    public PurchaseItem(Long id, Long purchaseId, Long productId, Long batchId, Integer qty, Double costPrice, Double gstRate) {
        this.id = id;
        this.purchaseId = purchaseId;
        this.productId = productId;
        this.batchId = batchId;
        this.qty = qty;
        this.costPrice = costPrice;
        this.gstRate = gstRate;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPurchaseId() { return purchaseId; }
    public void setPurchaseId(Long purchaseId) { this.purchaseId = purchaseId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }

    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }

    public Double getCostPrice() { return costPrice; }
    public void setCostPrice(Double costPrice) { this.costPrice = costPrice; }

    public Double getGstRate() { return gstRate; }
    public void setGstRate(Double gstRate) { this.gstRate = gstRate; }
}
