# Smart Inventory & Billing Management System

A console-based retail inventory control and GST billing application built with **Core Java (Java 17+), Object-Oriented Programming (OOP), Java Collections, Stream API, and File I/O**.

## Key Features

- **Object-Oriented Architecture:** Modular domain design separating `Product`, `InvoiceItem`, `Invoice`, `InventoryManager`, and CLI presentation (`Main`).
- **Real-Time Stock & Reorder Alerts:** Tracks available inventory, prevents overselling via exception validation, and flags items at or below minimum reorder thresholds (`LOW STOCK`).
- **Automated GST Tax Invoicing:** Calculates item-wise base totals, proportional discounts, slab-wise GST (`12%` / `18%`), and exports formatted `.txt` receipts under `invoices/`.
- **Persistent CSV Storage & Sales Audit Log:** Reads and updates `data/inventory.csv` automatically and appends every completed transaction to `data/daily_sales_log.csv`.

## Project Structure

```text
Smart-Inventory-Billing-System/
├── src/
│   ├── Main.java               # Interactive CLI menu & user input validation
│   ├── Product.java            # Encapsulated product model & CSV serialization
│   ├── InvoiceItem.java        # Line-item base & GST tax calculations
│   ├── Invoice.java            # Multi-item invoice builder & receipt formatter
│   └── InventoryManager.java   # Collections-backed stock engine & File I/O persistence
├── data/
│   └── inventory.csv           # Pre-seeded product catalog & stock levels
├── invoices/                   # Auto-generated customer GST invoice receipts
└── README.md                   # Project documentation
```

## How to Compile & Run

1. **Compile all Java source files:**
   ```bash
   cd Smart-Inventory-Billing-System
   mkdir -p out
   javac -d out src/*.java
   ```

2. **Run the application:**
   ```bash
   java -cp out Main
   ```
