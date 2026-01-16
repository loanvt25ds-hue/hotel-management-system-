package model;

import javafx.beans.property.*;

public class InvoiceItem {
    private final StringProperty description;
    private final IntegerProperty quantity;
    private final DoubleProperty unitPrice;
    private final DoubleProperty subTotal;

    public InvoiceItem(String desc, int qty, double price, double total) {
        this.description = new SimpleStringProperty(desc);
        this.quantity = new SimpleIntegerProperty(qty);
        this.unitPrice = new SimpleDoubleProperty(price);
        this.subTotal = new SimpleDoubleProperty(total);
    }

    public String getDescription() { return description.get(); }
    public int getQuantity() { return quantity.get(); }
    public double getUnitPrice() { return unitPrice.get(); }
    public double getSubTotal() { return subTotal.get(); }

    public StringProperty descriptionProperty() { return description; }
    public IntegerProperty quantityProperty() { return quantity; }
    public DoubleProperty unitPriceProperty() { return unitPrice; }
    public DoubleProperty subTotalProperty() { return subTotal; }
}
