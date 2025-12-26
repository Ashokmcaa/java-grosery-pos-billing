package grocerybill.models;

public class SaleItem {
    private Long id;
    private Long saleId;
    private Long productId;    // DB foreign key
    private Long batchId;      // Optional batch
    private Integer qty;
    private Double unitPrice;
    private Double itemDiscount;
    private Double gstRate;

    // Constructors
    public SaleItem() {}

    public SaleItem(Long id, Long saleId, Long productId, Long batchId, Integer qty, Double unitPrice, Double itemDiscount, Double gstRate) {
        this.id = id;
        this.saleId = saleId;
        this.productId = productId;
        this.batchId = batchId;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.itemDiscount = itemDiscount;
        this.gstRate = gstRate;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSaleId() { return saleId; }
    public void setSaleId(Long saleId) { this.saleId = saleId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }

    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }

    public Double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }

    public Double getItemDiscount() { return itemDiscount; }
    public void setItemDiscount(Double itemDiscount) { this.itemDiscount = itemDiscount; }

    public Double getGstRate() { return gstRate; }
    public void setGstRate(Double gstRate) { this.gstRate = gstRate; }
}
