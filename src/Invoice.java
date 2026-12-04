import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Invoice {
    private final String invoiceId;
    private final String customerName;
    private final String customerPhone;
    private final LocalDateTime createdAt;
    private final List<InvoiceItem> items;
    private final double discountPercent;

    public Invoice(String invoiceId, String customerName, String customerPhone, double discountPercent) {
        this.invoiceId = invoiceId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.createdAt = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.discountPercent = Math.max(0.0, Math.min(50.0, discountPercent));
    }

    public void addItem(InvoiceItem item) {
        items.add(item);
    }

    public String getInvoiceId() { return invoiceId; }
    public String getCustomerName() { return customerName; }
    public List<InvoiceItem> getItems() { return Collections.unmodifiableList(items); }

    public double getSubtotal() {
        return items.stream().mapToDouble(InvoiceItem::getBaseAmount).sum();
    }

    public double getDiscountAmount() {
        return getSubtotal() * (discountPercent / 100.0);
    }

    public double getTotalGst() {
        double ratio = (getSubtotal() > 0) ? (getSubtotal() - getDiscountAmount()) / getSubtotal() : 1.0;
        return items.stream().mapToDouble(InvoiceItem::getGstAmount).sum() * ratio;
    }

    public double getGrandTotal() {
        return (getSubtotal() - getDiscountAmount()) + getTotalGst();
    }

    public String formatReceipt() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================================\n");
        sb.append("                 SMART RETAIL STORE — TAX INVOICE                   \n");
        sb.append("====================================================================\n");
        sb.append(String.format("Invoice ID : %-22s Date: %s%n", invoiceId, createdAt.format(fmt)));
        sb.append(String.format("Customer   : %-22s Phone: %s%n", customerName, customerPhone));
        sb.append("--------------------------------------------------------------------\n");
        sb.append(String.format("%-8s %-22s %5s %10s %7s %11s%n", "ID", "Item", "Qty", "Rate(₹)", "GST%", "Total(₹)"));
        sb.append("--------------------------------------------------------------------\n");

        for (InvoiceItem item : items) {
            Product p = item.getProduct();
            sb.append(String.format(
                "%-8s %-22s %5d %10.2f %6.1f%% %11.2f%n",
                p.getProductId(),
                p.getName().length() > 22 ? p.getName().substring(0, 19) + "..." : p.getName(),
                item.getQuantity(),
                p.getUnitPrice(),
                p.getGstRate(),
                item.getTotalAmount()
            ));
        }

        sb.append("--------------------------------------------------------------------\n");
        sb.append(String.format("%54s : ₹%10.2f%n", "Subtotal", getSubtotal()));
        if (discountPercent > 0) {
            sb.append(String.format("%54s : -₹%9.2f%n", String.format("Discount (%.1f%%)", discountPercent), getDiscountAmount()));
        }
        sb.append(String.format("%54s : ₹%10.2f%n", "Total GST", getTotalGst()));
        sb.append(String.format("%54s : ₹%10.2f%n", "GRAND TOTAL", getGrandTotal()));
        sb.append("====================================================================\n");
        return sb.toString();
    }
}
