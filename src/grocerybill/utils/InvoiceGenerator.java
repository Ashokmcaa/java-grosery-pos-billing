package grocerybill.utils;

import grocerybill.models.Purchase;
import grocerybill.models.PurchaseItem;
import grocerybill.models.Sale;
import grocerybill.models.SaleItem;

import java.util.List;

public class InvoiceGenerator {

    /**
     * Generate Purchase Invoice (stub)
     * @param purchase Purchase object
     * @param items List of PurchaseItem
     */
    public static void generateInvoice(Purchase purchase, List<PurchaseItem> items) {
        System.out.println("----- PURCHASE INVOICE -----");
        System.out.println("Invoice No: " + purchase.getInvoiceNo());
        System.out.println("Supplier ID: " + purchase.getSupplierId());
        System.out.println("Total Amount: " + purchase.getTotalAmount());
        System.out.println("Purchase Date: " + purchase.getPurchaseDate());
        System.out.println("Items:");
        for (PurchaseItem item : items) {
            System.out.println("Product ID: " + item.getProductId() + 
                               ", Qty: " + item.getQty() + 
                               ", Cost: " + item.getCostPrice() + 
                               ", GST: " + item.getGstRate());
        }
        System.out.println("----------------------------");
        // TODO: PDF generation / Printing logic
    }

    /**
     * Generate Sale Invoice (stub)
     * @param sale Sale object
     * @param items List of SaleItem
     */
    public static void generateInvoice(Sale sale, List<SaleItem> items) {
        System.out.println("----- SALE INVOICE -----");
        System.out.println("Invoice No: " + sale.getInvoiceNo());
        System.out.println("Customer ID: " + sale.getCustomerId());
        System.out.println("Total Amount: " + sale.getTotalAmount());
        System.out.println("Discount: " + sale.getDiscountAmount());
        System.out.println("Tax: " + sale.getTaxAmount());
        System.out.println("Payment Method: " + sale.getPaymentMethod());
        System.out.println("Items:");
        for (SaleItem item : items) {
            System.out.println("Product ID: " + item.getProductId() + 
                               ", Qty: " + item.getQty() + 
                               ", Unit Price: " + item.getUnitPrice() + 
                               ", Discount: " + item.getItemDiscount() + 
                               ", GST: " + item.getGstRate());
        }
        System.out.println("------------------------");
        // TODO: PDF generation / Printing logic
    }
}
