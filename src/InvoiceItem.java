public class InvoiceItem {
    private final Product product;
    private final int quantity;

    public InvoiceItem(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }

    public double getBaseAmount() {
        return product.getUnitPrice() * quantity;
    }

    public double getGstAmount() {
        return getBaseAmount() * (product.getGstRate() / 100.0);
    }

    public double getTotalAmount() {
        return getBaseAmount() + getGstAmount();
    }
}
