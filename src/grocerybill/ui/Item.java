package grocerybill.ui;

import javafx.scene.control.Button;

public class Item {
    private String productName;
    private int quantity;
    private double price;
    private double amount;
    private Button action;

    public Item(String productName, int quantity, double price, double amount, Button action) {
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.amount = amount;
        this.action = action;
    }

    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getAmount() { return amount; }
    public Button getAction() { return action; }
}
