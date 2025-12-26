package grocerybill.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Purchase {
    private long id;
    private long supplierId;     // Foreign key to Supplier
    private String invoiceNo;
    private LocalDate purchaseDate;
    private double totalAmount;
    private long createdBy;      // User ID
    private LocalDateTime createdAt;

    // Default constructor
    public Purchase() {}

    // Parameterized constructor
    public Purchase(long id, long supplierId, String invoiceNo, LocalDate purchaseDate,
                    double totalAmount, long createdBy, LocalDateTime createdAt) {
        this.id = id;
        this.supplierId = supplierId;
        this.invoiceNo = invoiceNo;
        this.purchaseDate = purchaseDate;
        this.totalAmount = totalAmount;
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

    public long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(long supplierId) {
        this.supplierId = supplierId;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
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
        return "Purchase{" +
                "id=" + id +
                ", supplierId=" + supplierId +
                ", invoiceNo='" + invoiceNo + '\'' +
                ", purchaseDate=" + purchaseDate +
                ", totalAmount=" + totalAmount +
                ", createdBy=" + createdBy +
                ", createdAt=" + createdAt +
                '}';
    }
}
