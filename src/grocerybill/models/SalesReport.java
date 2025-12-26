package grocerybill.models;

import java.time.LocalDateTime;

public class SalesReport {
    private int id;
    private String invoiceNumber;
    private LocalDateTime saleDate;
    private double totalAmount;
    private int itemCount;

    // Constructors
    public SalesReport() {}

    public SalesReport(int id, String invoiceNumber, LocalDateTime saleDate, double totalAmount, int itemCount) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.saleDate = saleDate;
        this.totalAmount = totalAmount;
        this.itemCount = itemCount;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public LocalDateTime getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDateTime saleDate) { this.saleDate = saleDate; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public int getItemCount() { return itemCount; }
    public void setItemCount(int itemCount) { this.itemCount = itemCount; }
}