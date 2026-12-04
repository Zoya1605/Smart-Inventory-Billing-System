import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    private static final InventoryManager manager =
        new InventoryManager("data/inventory.csv", "data/daily_sales_log.csv", "invoices");
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("      SMART INVENTORY & BILLING MANAGEMENT SYSTEM (JAVA)    ");
        System.out.println("============================================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> displayProducts(manager.getAllProducts(), "CURRENT PRODUCT INVENTORY");
                    case "2" -> handleAddOrUpdateProduct();
                    case "3" -> handleRestock();
                    case "4" -> handleSearch();
                    case "5" -> displayProducts(manager.getLowStockProducts(), "LOW-STOCK REORDER ALERTS");
                    case "6" -> handleCreateInvoice();
                    case "7" -> manager.printSalesSummary();
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting system. Inventory saved.");
                    }
                    default -> System.out.println("Invalid option. Please select 0-7.");
                }
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1. View All Inventory");
        System.out.println("2. Add New Product");
        System.out.println("3. Restock Existing Product");
        System.out.println("4. Search Product by ID / Name / Category");
        System.out.println("5. View Low-Stock Alerts");
        System.out.println("6. Generate Customer GST Invoice");
        System.out.println("7. View Daily Sales Summary");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    private static void displayProducts(List<Product> products, String title) {
        System.out.println("\n--- " + title + " ---");
        if (products.isEmpty()) {
            System.out.println("No matching products found.");
            return;
        }
        System.out.printf("%-8s %-28s %-15s %10s %7s %7s %-10s%n",
            "ID", "Product Name", "Category", "Price(₹)", "GST%", "Stock", "Status");
        System.out.println("-------------------------------------------------------------------------------------------");
        for (Product p : products) {
            String status = p.isLowStock() ? "LOW STOCK" : "OK";
            System.out.printf("%-8s %-28s %-15s %10.2f %6.1f%% %7d %-10s%n",
                p.getProductId(), p.getName(), p.getCategory(),
                p.getUnitPrice(), p.getGstRate(), p.getStockQuantity(), status);
        }
    }

    private static void handleAddOrUpdateProduct() {
        System.out.print("Product ID (e.g., P107): ");
        String id = scanner.nextLine().trim().toUpperCase();
        System.out.print("Product Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Category: ");
        String category = scanner.nextLine().trim();
        System.out.print("Unit Price (₹): ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("GST Rate (% e.g., 12 or 18): ");
        double gst = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Initial Stock Quantity: ");
        int stock = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Minimum Reorder Level: ");
        int reorder = Integer.parseInt(scanner.nextLine().trim());

        Product product = new Product(id, name, category, price, gst, stock, reorder);
        manager.addOrRestockProduct(product);
        System.out.println("Product saved successfully to inventory.");
    }

    private static void handleRestock() {
        System.out.print("Enter Product ID to restock: ");
        String id = scanner.nextLine().trim();
        System.out.print("Quantity to add: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());
        manager.restockProduct(id, qty);
        System.out.println("Stock updated successfully.");
    }

    private static void handleSearch() {
        System.out.print("Enter keyword (ID, Name, or Category): ");
        String keyword = scanner.nextLine().trim();
        displayProducts(manager.searchProducts(keyword), "SEARCH RESULTS FOR '" + keyword + "'");
    }

    private static void handleCreateInvoice() {
        System.out.print("Customer Name: ");
        String custName = scanner.nextLine().trim();
        if (custName.isEmpty()) custName = "Walk-in Customer";
        System.out.print("Customer Phone: ");
        String custPhone = scanner.nextLine().trim();
        if (custPhone.isEmpty()) custPhone = "N/A";
        System.out.print("Discount % (0 if none): ");
        double discount = Double.parseDouble(scanner.nextLine().trim());

        String invoiceId = "INV-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Invoice invoice = new Invoice(invoiceId, custName, custPhone, discount);

        while (true) {
            System.out.print("Enter Product ID to add (or 'DONE' to finish): ");
            String pid = scanner.nextLine().trim();
            if (pid.equalsIgnoreCase("DONE")) break;

            Product p = manager.getProductById(pid);
            if (p == null) {
                System.out.println("Product not found. Try again.");
                continue;
            }
            System.out.printf("Selected: %s (Price: ₹%.2f | Available: %d) -> Enter Quantity: ",
                p.getName(), p.getUnitPrice(), p.getStockQuantity());
            int qty = Integer.parseInt(scanner.nextLine().trim());
            if (qty <= 0 || qty > p.getStockQuantity()) {
                System.out.println("Invalid or insufficient stock quantity.");
                continue;
            }
            invoice.addItem(new InvoiceItem(p, qty));
            System.out.println("Added to bill.");
        }

        if (invoice.getItems().isEmpty()) {
            System.out.println("Billing cancelled (no items added).");
            return;
        }

        manager.finalizeInvoice(invoice);
        System.out.println("\n" + invoice.formatReceipt());
        System.out.println("Saved invoice receipt to invoices/" + invoiceId + ".txt and logged sale.");
    }
}
