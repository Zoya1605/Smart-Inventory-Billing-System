import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class InventoryManager {
    private final Map<String, Product> inventory = new LinkedHashMap<>();
    private final String inventoryFilePath;
    private final String salesLogFilePath;
    private final String invoicesFolder;

    public InventoryManager(String inventoryFilePath, String salesLogFilePath, String invoicesFolder) {
        this.inventoryFilePath = inventoryFilePath;
        this.salesLogFilePath = salesLogFilePath;
        this.invoicesFolder = invoicesFolder;
        loadInventory();
    }

    public void loadInventory() {
        File file = new File(inventoryFilePath);
        if (!file.exists()) {
            seedDefaultInventory();
            saveInventory();
            return;
        }
        inventory.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Product p = Product.fromCsvRow(line);
                inventory.put(p.getProductId().toUpperCase(), p);
            }
        } catch (IOException e) {
            System.err.println("Error loading inventory CSV: " + e.getMessage());
        }
    }

    public void saveInventory() {
        File file = new File(inventoryFilePath);
        file.getParentFile().mkdirs();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write("product_id,name,category,unit_price,gst_rate,stock_quantity,reorder_level");
            bw.newLine();
            for (Product p : inventory.values()) {
                bw.write(p.toCsvRow());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving inventory CSV: " + e.getMessage());
        }
    }

    private void seedDefaultInventory() {
        addProductInternal(new Product("P101", "Wireless Mechanical Keyboard", "Electronics", 2499.00, 18.0, 18, 5));
        addProductInternal(new Product("P102", "Ergonomic USB-C Mouse", "Electronics", 899.00, 18.0, 25, 6));
        addProductInternal(new Product("P103", "27-Inch IPS Monitor", "Electronics", 14500.00, 18.0, 4, 5));
        addProductInternal(new Product("P104", "A4 Spiral Notebook Pack", "Stationery", 240.00, 12.0, 40, 10));
        addProductInternal(new Product("P105", "Insulated Steel Flask 1L", "Home & Office", 650.00, 12.0, 3, 8));
        addProductInternal(new Product("P106", "Laptop Backpack 15.6in", "Accessories", 1350.00, 18.0, 14, 5));
    }

    private void addProductInternal(Product p) {
        inventory.put(p.getProductId().toUpperCase(), p);
    }

    public void addOrRestockProduct(Product newProduct) {
        String key = newProduct.getProductId().toUpperCase();
        if (inventory.containsKey(key)) {
            Product existing = inventory.get(key);
            existing.addStock(newProduct.getStockQuantity());
            existing.setUnitPrice(newProduct.getUnitPrice());
        } else {
            inventory.put(key, newProduct);
        }
        saveInventory();
    }

    public void restockProduct(String productId, int quantity) {
        Product p = getProductById(productId);
        if (p == null) {
            throw new IllegalArgumentException("Product ID not found: " + productId);
        }
        p.addStock(quantity);
        saveInventory();
    }

    public Product getProductById(String productId) {
        return inventory.get(productId.trim().toUpperCase());
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(inventory.values());
    }

    public List<Product> searchProducts(String keyword) {
        String q = keyword.trim().toLowerCase();
        return inventory.values().stream()
            .filter(p -> p.getProductId().toLowerCase().contains(q)
                      || p.getName().toLowerCase().contains(q)
                      || p.getCategory().toLowerCase().contains(q))
            .collect(Collectors.toList());
    }

    public List<Product> getLowStockProducts() {
        return inventory.values().stream()
            .filter(Product::isLowStock)
            .sorted(Comparator.comparingInt(Product::getStockQuantity))
            .collect(Collectors.toList());
    }

    public void finalizeInvoice(Invoice invoice) {
        if (invoice.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot generate an empty invoice.");
        }
        // Deduct stock atomically
        for (InvoiceItem item : invoice.getItems()) {
            item.getProduct().deductStock(item.getQuantity());
        }
        saveInventory();
        exportInvoiceReceipt(invoice);
        appendDailySalesLog(invoice);
    }

    private void exportInvoiceReceipt(Invoice invoice) {
        File dir = new File(invoicesFolder);
        dir.mkdirs();
        File receiptFile = new File(dir, invoice.getInvoiceId() + ".txt");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(receiptFile))) {
            bw.write(invoice.formatReceipt());
        } catch (IOException e) {
            System.err.println("Failed to write invoice file: " + e.getMessage());
        }
    }

    private void appendDailySalesLog(Invoice invoice) {
        File logFile = new File(salesLogFilePath);
        logFile.getParentFile().mkdirs();
        boolean writeHeader = !logFile.exists();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(logFile, true))) {
            if (writeHeader) {
                bw.write("date,invoice_id,customer_name,items_count,subtotal,discount,gst_total,grand_total");
                bw.newLine();
            }
            bw.write(String.join(",",
                LocalDate.now().toString(),
                invoice.getInvoiceId(),
                invoice.getCustomerName().replace(",", " "),
                String.valueOf(invoice.getItems().size()),
                String.format("%.2f", invoice.getSubtotal()),
                String.format("%.2f", invoice.getDiscountAmount()),
                String.format("%.2f", invoice.getTotalGst()),
                String.format("%.2f", invoice.getGrandTotal())
            ));
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Failed to update sales log: " + e.getMessage());
        }
    }

    public void printSalesSummary() {
        File logFile = new File(salesLogFilePath);
        if (!logFile.exists()) {
            System.out.println("No sales recorded yet.");
            return;
        }
        int totalInvoices = 0;
        double totalRevenue = 0.0;
        double totalGst = 0.0;

        try (BufferedReader br = new BufferedReader(new FileReader(logFile))) {
            String line = br.readLine(); // header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] cols = line.split(",");
                if (cols.length >= 8) {
                    totalInvoices++;
                    totalGst += Double.parseDouble(cols[6]);
                    totalRevenue += Double.parseDouble(cols[7]);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading sales log: " + e.getMessage());
            return;
        }

        System.out.println("\n--- CUMULATIVE SALES SUMMARY ---");
        System.out.printf("Total Invoices Generated : %d%n", totalInvoices);
        System.out.printf("Total GST Collected      : ₹%.2f%n", totalGst);
        System.out.printf("Total Gross Revenue      : ₹%.2f%n", totalRevenue);
    }
}
