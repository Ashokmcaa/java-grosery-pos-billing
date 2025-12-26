package grocerybill.models;

import java.time.LocalDateTime;

public class Sale {
    private long id;
    private String invoiceNo;
    private long customerId;     // Foreign key to Customer
    private double totalAmount;
    private double taxAmount;
    private double discountAmount;
    private double paidAmount;
    private String paymentMethod; // 'CASH', 'CARD', 'UPI', 'SPLIT'
    private long createdBy;       // User ID
    private LocalDateTime createdAt;

    // Default constructor
    public Sale() {}

    // Parameterized constructor
    public Sale(long id, String invoiceNo, long customerId, double totalAmount, double taxAmount,
                double discountAmount, double paidAmount, String paymentMethod,
                long createdBy, LocalDateTime createdAt) {
        this.id = id;
        this.invoiceNo = invoiceNo;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.taxAmount = taxAmount;
        this.discountAmount = discountAmount;
        this.paidAmount = paidAmount;
        this.paymentMethod = paymentMethod;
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

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(double paidAmount) {
        this.paidAmount = paidAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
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
        return "Sale{" +
                "id=" + id +
                ", invoiceNo='" + invoiceNo + '\'' +
                ", customerId=" + customerId +
                ", totalAmount=" + totalAmount +
                ", taxAmount=" + taxAmount +
                ", discountAmount=" + discountAmount +
                ", paidAmount=" + paidAmount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", createdBy=" + createdBy +
                ", createdAt=" + createdAt +
                '}';
    }
}
