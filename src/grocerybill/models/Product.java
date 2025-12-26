package grocerybill.models;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class Product {
    private IntegerProperty id;
    private StringProperty name;
    private StringProperty sku;
    private StringProperty barcode;
    private StringProperty unit;
    private StringProperty hsnCode;
    private DoubleProperty mrp;
    private DoubleProperty purchasePrice;
    private DoubleProperty salePrice;
    private DoubleProperty gstRate;
    private BooleanProperty igstApplicable;
    private IntegerProperty reorderLevel;
    private DoubleProperty quantity; // DoubleProperty for decimal quantities
    private ObjectProperty<LocalDateTime> createdAt;
    private ObjectProperty<LocalDateTime> updatedAt;

    // Default constructor
    public Product() {
        this.id = new SimpleIntegerProperty(0);
        this.name = new SimpleStringProperty("");
        this.sku = new SimpleStringProperty("");
        this.barcode = new SimpleStringProperty("");
        this.unit = new SimpleStringProperty("");
        this.hsnCode = new SimpleStringProperty("");
        this.mrp = new SimpleDoubleProperty(0.0);
        this.purchasePrice = new SimpleDoubleProperty(0.0);
        this.salePrice = new SimpleDoubleProperty(0.0);
        this.gstRate = new SimpleDoubleProperty(0.0);
        this.igstApplicable = new SimpleBooleanProperty(false);
        this.reorderLevel = new SimpleIntegerProperty(0);
        this.quantity = new SimpleDoubleProperty(0.0);
        this.createdAt = new SimpleObjectProperty<>(LocalDateTime.now());
        this.updatedAt = new SimpleObjectProperty<>(LocalDateTime.now());
    }

    // Constructor for new product
    public Product(String name, String sku, String barcode, String unit, String hsnCode, 
                  double mrp, double purchasePrice, double salePrice, double gstRate, 
                  boolean igstApplicable, int reorderLevel, double quantity) {
        this.id = new SimpleIntegerProperty(0);
        this.name = new SimpleStringProperty(name);
        this.sku = new SimpleStringProperty(sku);
        this.barcode = new SimpleStringProperty(barcode);
        this.unit = new SimpleStringProperty(unit);
        this.hsnCode = new SimpleStringProperty(hsnCode);
        this.mrp = new SimpleDoubleProperty(mrp);
        this.purchasePrice = new SimpleDoubleProperty(purchasePrice);
        this.salePrice = new SimpleDoubleProperty(salePrice);
        this.gstRate = new SimpleDoubleProperty(gstRate);
        this.igstApplicable = new SimpleBooleanProperty(igstApplicable);
        this.reorderLevel = new SimpleIntegerProperty(reorderLevel);
        this.quantity = new SimpleDoubleProperty(quantity);
        this.createdAt = new SimpleObjectProperty<>(LocalDateTime.now());
        this.updatedAt = new SimpleObjectProperty<>(LocalDateTime.now());
    }

    // Constructor with ID
    public Product(int id, String name, String sku, String barcode, String unit, String hsnCode, 
                  double mrp, double purchasePrice, double salePrice, double gstRate, 
                  boolean igstApplicable, int reorderLevel, double quantity,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.sku = new SimpleStringProperty(sku);
        this.barcode = new SimpleStringProperty(barcode);
        this.unit = new SimpleStringProperty(unit);
        this.hsnCode = new SimpleStringProperty(hsnCode);
        this.mrp = new SimpleDoubleProperty(mrp);
        this.purchasePrice = new SimpleDoubleProperty(purchasePrice);
        this.salePrice = new SimpleDoubleProperty(salePrice);
        this.gstRate = new SimpleDoubleProperty(gstRate);
        this.igstApplicable = new SimpleBooleanProperty(igstApplicable);
        this.reorderLevel = new SimpleIntegerProperty(reorderLevel);
        this.quantity = new SimpleDoubleProperty(quantity);
        this.createdAt = new SimpleObjectProperty<>(createdAt);
        this.updatedAt = new SimpleObjectProperty<>(updatedAt);
    }

    // Getters and Setters
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }
    public StringProperty nameProperty() { return name; }

    public String getSku() { return sku.get(); }
    public void setSku(String sku) { this.sku.set(sku); }
    public StringProperty skuProperty() { return sku; }

    public String getBarcode() { return barcode.get(); }
    public void setBarcode(String barcode) { this.barcode.set(barcode); }
    public StringProperty barcodeProperty() { return barcode; }

    public String getUnit() { return unit.get(); }
    public void setUnit(String unit) { this.unit.set(unit); }
    public StringProperty unitProperty() { return unit; }

    public String getHsnCode() { return hsnCode.get(); }
    public void setHsnCode(String hsnCode) { this.hsnCode.set(hsnCode); }
    public StringProperty hsnCodeProperty() { return hsnCode; }

    public double getMrp() { return mrp.get(); }
    public void setMrp(double mrp) { this.mrp.set(mrp); }
    public DoubleProperty mrpProperty() { return mrp; }

    public double getPurchasePrice() { return purchasePrice.get(); }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice.set(purchasePrice); }
    public DoubleProperty purchasePriceProperty() { return purchasePrice; }

    public double getSalePrice() { return salePrice.get(); }
    public void setSalePrice(double salePrice) { this.salePrice.set(salePrice); }
    public DoubleProperty salePriceProperty() { return salePrice; }

    public double getGstRate() { return gstRate.get(); }
    public void setGstRate(double gstRate) { this.gstRate.set(gstRate); }
    public DoubleProperty gstRateProperty() { return gstRate; }

    public boolean isIgstApplicable() { return igstApplicable.get(); }
    public void setIgstApplicable(boolean igstApplicable) { this.igstApplicable.set(igstApplicable); }
    public BooleanProperty igstApplicableProperty() { return igstApplicable; }

    public int getReorderLevel() { return reorderLevel.get(); }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel.set(reorderLevel); }
    public IntegerProperty reorderLevelProperty() { return reorderLevel; }

    public double getQuantity() { return quantity.get(); }
    public void setQuantity(double quantity) { this.quantity.set(quantity); }
    public DoubleProperty quantityProperty() { return quantity; }

    public LocalDateTime getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt.set(createdAt); }
    public ObjectProperty<LocalDateTime> createdAtProperty() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt.get(); }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt.set(updatedAt); }
    public ObjectProperty<LocalDateTime> updatedAtProperty() { return updatedAt; }

    // Calculate amount for billing - SIMPLE MULTIPLICATION
    public double getAmount() {
        return getSalePrice() * getQuantity();
    }
    
    public DoubleProperty amountProperty() { 
        return new SimpleDoubleProperty(getAmount()); 
    }

    @Override
    public String toString() {
        return getName() + " - ₹" + getSalePrice();
    }
}