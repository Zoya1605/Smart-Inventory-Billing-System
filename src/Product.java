public class Product {
    private String productId;
    private String name;
    private String category;
    private double unitPrice;
    private double gstRate;
    private int stockQuantity;
    private int reorderLevel;

    public Product(String productId, String name, String category, double unitPrice, double gstRate, int stockQuantity, int reorderLevel) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.gstRate = gstRate;
        this.stockQuantity = stockQuantity;
        this.reorderLevel = reorderLevel;
    }

    public String getProductId() { return productId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getUnitPrice() { return unitPrice; }
    public double getGstRate() { return gstRate; }
    public int getStockQuantity() { return stockQuantity; }
    public int getReorderLevel() { return reorderLevel; }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice <= 0) throw new IllegalArgumentException("Unit price must be positive.");
        this.unitPrice = unitPrice;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Restock quantity must be positive.");
        this.stockQuantity += quantity;
    }

    public void deductStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Sale quantity must be positive.");
        if (quantity > this.stockQuantity) {
            throw new IllegalStateException("Insufficient stock for " + name + " (Available: " + stockQuantity + ")");
        }
        this.stockQuantity -= quantity;
    }

    public boolean isLowStock() {
        return stockQuantity <= reorderLevel;
    }

    public String toCsvRow() {
        return String.join(",",
            productId,
            name.replace(",", " "),
            category.replace(",", " "),
            String.format("%.2f", unitPrice),
            String.format("%.2f", gstRate),
            String.valueOf(stockQuantity),
            String.valueOf(reorderLevel)
        );
    }

    public static Product fromCsvRow(String line) {
        String[] parts = line.split(",");
        if (parts.length < 7) {
            throw new IllegalArgumentException("Invalid product CSV record: " + line);
        }
        return new Product(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            Double.parseDouble(parts[3].trim()),
            Double.parseDouble(parts[4].trim()),
            Integer.parseInt(parts[5].trim()),
            Integer.parseInt(parts[6].trim())
        );
    }
}
