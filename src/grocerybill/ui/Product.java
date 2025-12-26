package grocerybill.ui;

import javafx.beans.property.*;

public class Product {

    private final IntegerProperty id;
    private final StringProperty name;
    private final DoubleProperty price;
    private final IntegerProperty stock;
    private final IntegerProperty qty;

    // Constructor with ID, name, price, stock, qty
    public Product(int id, String name, double price, int stock, int qty) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.price = new SimpleDoubleProperty(price);
        this.stock = new SimpleIntegerProperty(stock);
        this.qty = new SimpleIntegerProperty(qty);
    }

    // Constructor without ID (auto-generated ID possible)
    public Product(String name, double price, int qty) {
        this.id = new SimpleIntegerProperty(0);
        this.name = new SimpleStringProperty(name);
        this.price = new SimpleDoubleProperty(price);
        this.stock = new SimpleIntegerProperty(0);
        this.qty = new SimpleIntegerProperty(qty);
    }

    // ID
    public int getId() { return id.get(); }
    public void setId(int value) { id.set(value); }
    public IntegerProperty idProperty() { return id; }

    // Name
    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    // Price
    public double getPrice() { return price.get(); }
    public void setPrice(double value) { price.set(value); }
    public DoubleProperty priceProperty() { return price; }

    // Stock
    public int getStock() { return stock.get(); }
    public void setStock(int value) { stock.set(value); }
    public IntegerProperty stockProperty() { return stock; }

    // Quantity in current bill
    public int getQty() { return qty.get(); }
    public void setQty(int value) { qty.set(value); }
    public IntegerProperty qtyProperty() { return qty; }
    
    

    // Total amount for this product
    public double getAmount() {
        return getPrice() * getQty();
    }

    @Override
    public String toString() {
        return getName(); // For ComboBox / ChoiceDialog display
    }
}
