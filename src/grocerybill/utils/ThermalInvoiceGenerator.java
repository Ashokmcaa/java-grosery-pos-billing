package grocerybill.utils;

import grocerybill.models.Product;
import grocerybill.dao.SalesDAO;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

public class ThermalInvoiceGenerator {
    private static final SalesDAO salesDAO = new SalesDAO();
    private static final Random random = new Random();

    public static void generateInvoice(List<Product> items, double grandTotal) {
        try {
            // Create receipts directory if it doesn't exist
            java.nio.file.Path receiptsDir = java.nio.file.Paths.get("receipts");
            if (!java.nio.file.Files.exists(receiptsDir)) {
                java.nio.file.Files.createDirectories(receiptsDir);
            }

            // Generate invoice number
            String invoiceNumber = generateInvoiceNumber();
            
            // Save sale to database
            saveSaleToDatabase(invoiceNumber, items, grandTotal);

            // Generate thermal receipt
            String receiptContent = generateReceiptContent(items, grandTotal, invoiceNumber);
            
            // Write to file
            String filename = "receipts/thermal_receipt_" + invoiceNumber + ".txt";
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(receiptContent);
            }

            // Also create a generic receipt file for printing
            String genericFilename = "receipts/thermal_receipt.txt";
            try (FileWriter writer = new FileWriter(genericFilename)) {
                writer.write(receiptContent);
            }

            System.out.println("Thermal receipt generated: " + filename);
            printReceiptPreview(receiptContent);

        } catch (IOException e) {
            System.err.println("Error generating thermal receipt: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void saveSaleToDatabase(String invoiceNumber, List<Product> items, double grandTotal) {
        try {
            // Convert items to simple string representation
            String itemsJson = convertItemsToString(items);
            
            // Save to database
            boolean success = salesDAO.saveSale(invoiceNumber, grandTotal, items.size(), itemsJson);
            
            if (success) {
                System.out.println("Sale saved to database with invoice: " + invoiceNumber);
            } else {
                System.err.println("Failed to save sale to database");
            }
        } catch (Exception e) {
            System.err.println("Error saving sale to database: " + e.getMessage());
        }
    }

    private static String convertItemsToString(List<Product> items) {
        StringBuilder dataBuilder = new StringBuilder();
        
        for (int i = 0; i < items.size(); i++) {
            Product item = items.get(i);
            dataBuilder.append(item.getName())
                      .append("|").append(item.getBarcode())
                      .append("|").append(item.getQuantity())
                      .append("|").append(item.getUnit())
                      .append("|").append(item.getSalePrice())
                      .append("|").append(item.getAmount());
            
            if (i < items.size() - 1) {
                dataBuilder.append(";");
            }
        }
        
        return dataBuilder.toString();
    }

    private static String generateInvoiceNumber() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMdd");
        String datePart = LocalDateTime.now().format(formatter);
        String randomPart = String.format("%04d", random.nextInt(10000));
        return datePart + randomPart;
    }

    private static String generateReceiptContent(List<Product> items, double grandTotal, String invoiceNumber) {
        StringBuilder receipt = new StringBuilder();
        
        // Header
        receipt.append("================================\n");
        receipt.append("          GROCERY MART\n");
        receipt.append("    Your Neighborhood Store\n");
        receipt.append("        123 Main Street\n");
        receipt.append("         City - 560001\n");
        receipt.append("         Ph: 9876543210\n");
        receipt.append("================================\n");
        
        // Date and Invoice
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yy/MM/dd HH:mm");
        receipt.append("Date: ").append(LocalDateTime.now().format(dtf)).append("\n");
        receipt.append("Bill No: ").append(invoiceNumber).append("\n");
        receipt.append("--------------------------------\n");
        
        // Items Header
        receipt.append(String.format("%-15s %3s %-8s\n", "ITEM", "QTY", "AMOUNT"));
        receipt.append("--------------------------------\n");
        
        // Items
        for (Product item : items) {
            String name = item.getName();
            if (name.length() > 12) {
                name = name.substring(0, 12) + "...";
            }
            
            String qty = String.format("%.0f%s", item.getQuantity(), item.getUnit().toLowerCase());
            if (qty.length() > 3) {
                qty = qty.substring(0, 3);
            }
            
            String amount = String.format("%.2f", item.getAmount());
            receipt.append(String.format("%-15s %3s %8s\n", name, qty, amount));
        }
        
        receipt.append("--------------------------------\n");
        
        // Total
        receipt.append(String.format("TOTAL: %20.2f\n", grandTotal));
        receipt.append("================================\n");
        
        // Footer
        receipt.append("           Thank You!\n");
        receipt.append("          Visit Again!\n");
        receipt.append("\n");
        receipt.append("        --- CUT HERE ---\n");
        
        return receipt.toString();
    }

    private static void printReceiptPreview(String receiptContent) {
        System.out.println("\n==================================================");
        System.out.println("          THERMAL RECEIPT PREVIEW");
        System.out.println("==================================================");
        System.out.println(receiptContent);
    }

    // Method to test the sales DAO
    public static void testSalesDAO() {
        try {
            SalesDAO salesDAO = new SalesDAO();
            salesDAO.testConnection();
            
            // Test daily reports
            List<grocerybill.models.SalesReport> todaySales = salesDAO.getSalesByDate(java.time.LocalDate.now());
            System.out.println("Today's sales count: " + todaySales.size());
            
        } catch (Exception e) {
            System.err.println("Error testing SalesDAO: " + e.getMessage());
            e.printStackTrace();
        }
    }
}