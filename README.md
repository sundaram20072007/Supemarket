# Supermarket Management System

**Course:** 22IT321 – Object Oriented Programming  
**Students:** Sundaram R (Reg. No: 2503917720521112), Sankarasubramanian A (Reg. No: 2503917720521096)  
**Technology:** Java JDK 17+, Java Swing, Java AWT, Java Collections Framework, Java I/O, SwingWorker  
**Repository:** https://github.com/sundaram20072007/Supemarket.git  

---

## 1. Project Overview

The **Supermarket Management System** is an offline Java Swing desktop GUI application designed to automate everyday retail store operations including product catalog management, stock monitoring, shopping cart management, GST-enabled billing, receipt generation, and sales auditing.

- **Why it is developed:** Manual supermarket billing and register-based inventory tracking are slow, error-prone, and difficult to audit. This application digitizes billing calculations, enforces stock limits before checkout, and persists all changes automatically to local CSV files.
- **Who uses it:**
  - **Admin:** Manages products (add, update, remove, search, filter), monitors inventory and low-stock alerts, restocks products, authorizes discounts/GST rates, and audits complete store sales history.
  - **Cashier:** Browses available products, searches/filters items, builds customer carts, records Cash/UPI/Card checkouts, prints/views receipts, and inspects personal sales records.
- **Why Java Swing and OOP:** Java Swing provides a lightweight, cross-platform desktop GUI without external frameworks or database setup. Object-Oriented Programming (encapsulation, abstraction, inheritance, polymorphism, custom checked exceptions, and layered services) keeps the codebase modular, extensible, and easy to understand for a college OOP mini-project.

---

## 2. Implemented Features

- **Role-Based Login:** `LoginFrame` authenticates Admin (`admin` / `admin123`) and Cashier sessions (Name + Employee ID) with `JOptionPane` validation alerts and logout support.
- **Product Management:** Full CRUD (`Add`, `Update`, `Remove`, `View All`) with duplicate ID prevention, non-negative price/quantity validation, search by ID/name, and category filtering across 7 supermarket categories (`Fruits and Vegetables`, `Dairy Products`, `Beverages`, `Snacks`, `Groceries`, `Personal Care`, `Household Items`), seeded with 20 sample products.
- **Inventory Management & Low-Stock Alerts:** Live stock tracking, restocking (`+Qty`), exact quantity updates, automatic stock deduction after checkout, and clear amber/red alerts for low-stock (`<= 5` units) and out-of-stock (`0` units) items.
- **Product Browsing & Shopping Cart:** Dual-pane POS screen allowing cashiers to search/filter products, add quantities, merge duplicate product additions automatically, update or remove cart items, and block quantities exceeding available stock.
- **Billing, GST, Discount & Receipt Generation:** Computes `Item Total = Quantity × Unit Price`, `Subtotal`, `Taxable Amount = Subtotal - Discount`, configurable `GST` (default **5.00%**), and `Final Total = Taxable Amount + GST`. Bill-level discounts and GST overrides are restricted to Admin (or Cashier with Admin password override). Records transaction type (`Cash`, `UPI`, or `Card`) and opens a formatted `ReceiptFrame`.
- **Sales History:** Read-only audit view (`SalesHistoryFrame`) displaying completed bills and itemized line details (`sales_details.txt`). Admin can view all sales, search by Bill ID, filter by date, and view store revenue totals; Cashiers view their own sales.
- **Admin Dashboard:** Real-time summary cards (Total Products, Total Stock Units, Low Stock Count, Out-of-Stock Count, Total Sales Revenue, Total Completed Bills), quick navigation buttons, and a live low-stock alert table.
- **Offline CSV Persistence:** Automatically creates `data/` and persists `products.txt`, `sales.txt`, and `sales_details.txt` using `SwingWorker` background threads and `synchronized` service methods.

---

## 3. Architecture

The application follows a clean layered desktop architecture:

**UI (`ui`) → Service (`service`) → Model (`model`) → FileManager (`util`) → Data Files (`data/`)**

```mermaid
flowchart LR
    Main["com.supermarket<br/>Main"]
    UI["com.supermarket.ui<br/>Swing JFrames & AppContext"]
    Service["com.supermarket.service<br/>ProductService, InventoryService, BillingService"]
    Model["com.supermarket.model<br/>User, Admin, Cashier, Product,<br/>GroceryProduct, PackagedProduct, Billable, CartItem, Bill, BillItem"]
    Util["com.supermarket.util<br/>FileManager (CSV Java I/O)"]
    Ex["com.supermarket.exception<br/>InvalidProductException, InsufficientStockException, InvalidInputException"]
    Data[("data/<br/>products.txt, sales.txt, sales_details.txt")]

    Main --> UI
    UI --> Service
    UI --> Model
    UI --> Ex
    Service --> Model
    Service --> Util
    Service --> Ex
    Util --> Model
    Util --> Data
```

### Package Responsibilities
- `com.supermarket`: Launches the Swing Event Dispatch Thread via `Main.java`.
- `com.supermarket.model`: Domain entities (`User`, `Admin`, `Cashier`, `Product`, `GroceryProduct`, `PackagedProduct`, `Billable`, `CartItem`, `Bill`, `BillItem`).
- `com.supermarket.service`: Business logic, validation, search/filter, synchronized stock deduction, billing math, and `SwingWorker` persistence (`ProductService`, `InventoryService`, `BillingService`).
- `com.supermarket.util`: `FileManager` for UTF-8 CSV reading/writing, directory initialization, and default product seeding.
- `com.supermarket.exception`: Custom checked exceptions (`InvalidProductException`, `InsufficientStockException`, `InvalidInputException`).
- `com.supermarket.ui`: All Java Swing `JFrame` screens, shared `AppContext`, and `UITheme` styling constants.

---

## 4. Implementation Details

### End-to-End Workflow
`Login` → `Dashboard` → `Browse Products` → `Add to Cart` → `Update Quantity` → `Proceed to Checkout` → `Calculate Subtotal, Discount & GST` → `Confirm Sale` → `Synchronized Stock Reduction` → `Generate Unique Bill ID & Receipt` → `Background Save via SwingWorker`

### Billing Formulas & Configuration
- **Default GST Rate:** `5.00%` (`BillingService.DEFAULT_GST_RATE = 5.0`), configurable during billing by Admin or Admin-authorized override.
- **Low-Stock Threshold:** `5` units (`Product.LOW_STOCK_THRESHOLD = 5`).
- **Formulas:**
  - `Item Total = Quantity × Unit Price`
  - `Subtotal = Σ Item Total`
  - `Taxable Amount = Subtotal − Discount`
  - `GST Amount = Taxable Amount × GST Rate / 100`
  - `Final Total = Taxable Amount + GST Amount`

### CSV File Formats
- **`data/products.txt`**: `P101,Amul Taaza Milk,Dairy Products,Amul,30.00,50,Litre,2027-01-15`
- **`data/sales.txt`**: `BILL1001,Rahul Sharma [EMP101],2026-12-01 10:15:30,260.00,10.00,12.50,262.50,UPI,5.00`
- **`data/sales_details.txt`**: `BILL1001,P101,Amul Taaza Milk,2,30.00,60.00`

### Real Code Examples

**Method Overloading & Synchronized Checkout (`BillingService.java`):**
```java
public double calculateTotal(int quantity, double price) {
    return Math.round(quantity * price * 100.0) / 100.0;
}

public double calculateTotal(int quantity, double price, double discount) {
    double gross = calculateTotal(quantity, price);
    return Math.round(Math.max(0.0, gross - discount) * 100.0) / 100.0;
}
```

**Background Persistence with `SwingWorker` (`InventoryService.java`):**
```java
public void saveInventoryInBackground(Runnable onSuccess, Consumer<Exception> onError) {
    final List<Product> snapshot = productService.getAllProducts();
    SwingWorker<Void, Void> worker = new SwingWorker<>() {
        private Exception error;

        @Override
        protected Void doInBackground() {
            try {
                fileManager.saveProducts(snapshot);
            } catch (Exception e) {
                error = e;
            }
            return null;
        }

        @Override
        protected void done() {
            if (error != null && onError != null) {
                onError.accept(error);
            } else if (onSuccess != null) {
                onSuccess.run();
            }
        }
    };
    worker.execute();
}
```

---

## 5. OOP Concepts Implemented

| Concept | Implementation File | Class / Method | Explanation |
|---|---|---|---|
| **Encapsulation** | `Product.java`, `User.java`, `Bill.java`, `CartItem.java`, `BillItem.java` | Private fields & public getters/setters | Protects internal state (prices, stock quantities, bill totals) and enforces controlled mutation. |
| **Abstraction** | `User.java`, `Product.java`, `Billable.java` | `abstract class User`, `abstract class Product`, `interface Billable` | Defines common contracts (`getRole()`, `getUnitPrice()`, `getProductType()`, `calculateTotal()`) without exposing implementation details. |
| **Inheritance** | `Admin.java`, `Cashier.java`, `GroceryProduct.java`, `PackagedProduct.java` | `Admin extends User`, `Cashier extends User`, `GroceryProduct extends Product`, `PackagedProduct extends Product` | Reuses base fields and behaviors while specializing role metadata and product types. |
| **Polymorphism (Overriding)** | `Admin.java`, `Cashier.java`, `GroceryProduct.java`, `PackagedProduct.java`, `CartItem.java`, `Bill.java` | `getRole()`, `getUnitPrice()`, `getProductType()`, `calculateTotal()` | Resolves specialized behavior dynamically at runtime across `User`, `Product`, and `Billable` references. |
| **Polymorphism (Overloading)** | `BillingService.java`, `ProductService.java` | `calculateTotal(int, double)` / `calculateTotal(int, double, double)`, `searchProducts(String)` / `searchProducts(String, String)` | Provides compile-time overloaded billing and search operations invoked directly by UI screens. |
| **Exception Handling** | `InvalidProductException.java`, `InsufficientStockException.java`, `InvalidInputException.java` | Checked exceptions + `try/catch/finally` | Prevents duplicate IDs, negative values, and overselling while safely closing I/O streams and displaying `JOptionPane` alerts. |
| **Multithreading** | `BillingService.java`, `InventoryService.java`, `ProductService.java` | `SwingWorker`, `synchronized` methods | Keeps the Swing GUI responsive during file I/O and ensures thread-safe stock deduction. |
| **File Handling** | `FileManager.java` | `loadProducts()`, `saveProducts()`, `loadSales()`, `saveSales()` | Uses UTF-8 `BufferedReader`/`BufferedWriter` for local CSV persistence and automatic data seeding. |
| **Collections** | `ProductService.java`, `BillingService.java`, `AppContext.java` | `ArrayList<Product>`, `HashMap<String, Product>`, `ArrayList<CartItem>`, `HashMap<String, Bill>`, `Set<String>` | Provides ordered listings and O(1) lookup by Product ID and Bill ID. |
| **Event Handling** | `LoginFrame.java`, `ProductManagementFrame.java`, `InventoryFrame.java`, `SalesHistoryFrame.java` | `ActionListener`, `ItemListener`, `ListSelectionListener`, `WindowListener` | Handles button actions, category/role dropdown changes, table row selection, and saving on window close. |

---

## 6. How to Run

### Prerequisites
- **Java JDK 17 or higher** (`javac` and `java` available in `PATH`)

### Default Admin Credentials
- **Role:** `Admin`
- **Username:** `admin`
- **Password:** `admin123`

*(Cashiers sign in by selecting `Cashier` and entering any Cashier Name and Employee ID, e.g. `Rahul Sharma` / `EMP101`.)*

### Windows PowerShell
```powershell
# Compile
mkdir out -Force | Out-Null
javac -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })

# Run application GUI
java -cp out com.supermarket.Main

# Create runnable JAR
jar cfm SupermarketManagement.jar manifest.txt -C out .

# Run via JAR
java -jar SupermarketManagement.jar
```
Or simply double-click / run `.\run.bat`.

### Linux / macOS Bash
```bash
# Compile
mkdir -p out
javac -d out $(find src -name "*.java")

# Run application GUI
java -cp out com.supermarket.Main

# Create runnable JAR
jar cfm SupermarketManagement.jar manifest.txt -C out .

# Run via JAR
java -jar SupermarketManagement.jar
```
Or run `./run.sh`.

---

## 7. Folder Structure

```text
Supemarket/
├── .gitignore
├── README.md
├── SupermarketManagement.jar
├── manifest.txt
├── run.bat
├── run.sh
├── data/
│   ├── products.txt
│   ├── sales.txt
│   └── sales_details.txt
├── docs/
│   ├── class_diagram.md
│   ├── oop_concepts.md
│   ├── package_diagram.md
│   ├── requirements.md
│   ├── sample_output.md
│   └── screenshots/
│       ├── 01_login_screen.png
│       ├── 02_admin_dashboard.png
│       ├── 03_cashier_dashboard.png
│       ├── 04_product_list.png
│       ├── 05_product_search_filter.png
│       ├── 06_shopping_cart.png
│       ├── 07_billing_confirmation.png
│       ├── 08_generated_receipt.png
│       ├── 09_inventory_screen.png
│       ├── 10_low_stock_alert.png
│       ├── 11_sales_history.png
│       ├── 12_add_product.png
│       ├── 13_update_product.png
│       ├── 14_remove_product.png
│       └── 15_error_dialog.png
├── report/
│   └── SupermarketManagement_Report.docx
├── src/
│   └── com/supermarket/
│       ├── Main.java
│       ├── exception/
│       │   ├── InsufficientStockException.java
│       │   ├── InvalidInputException.java
│       │   └── InvalidProductException.java
│       ├── model/
│       │   ├── Admin.java
│       │   ├── Bill.java
│       │   ├── BillItem.java
│       │   ├── Billable.java
│       │   ├── CartItem.java
│       │   ├── Cashier.java
│       │   ├── GroceryProduct.java
│       │   ├── PackagedProduct.java
│       │   ├── Product.java
│       │   └── User.java
│       ├── service/
│       │   ├── BillingService.java
│       │   ├── InventoryService.java
│       │   └── ProductService.java
│       ├── ui/
│       │   ├── AdminDashboardFrame.java
│       │   ├── AppContext.java
│       │   ├── BillingFrame.java
│       │   ├── CashierDashboardFrame.java
│       │   ├── InventoryFrame.java
│       │   ├── LoginFrame.java
│       │   ├── ProductManagementFrame.java
│       │   ├── ReceiptFrame.java
│       │   ├── SalesHistoryFrame.java
│       │   ├── ShoppingCartFrame.java
│       │   └── UITheme.java
│       └── util/
│           └── FileManager.java
└── tools/
    ├── CaptureScreens.java
    └── SystemVerificationTest.java
```

---

## 8. Screenshots

### Login & Dashboards
| Login Screen | Admin Dashboard | Cashier Dashboard |
|---|---|---|
| ![Login Screen](docs/screenshots/01_login_screen.png) | ![Admin Dashboard](docs/screenshots/02_admin_dashboard.png) | ![Cashier Dashboard](docs/screenshots/03_cashier_dashboard.png) |

### Product & Inventory Management
| Product Catalog | Category Filter | Inventory Management | Low-Stock Alerts |
|---|---|---|---|
| ![Product List](docs/screenshots/04_product_list.png) | ![Filter](docs/screenshots/05_product_search_filter.png) | ![Inventory](docs/screenshots/09_inventory_screen.png) | ![Low Stock](docs/screenshots/10_low_stock_alert.png) |

### Shopping Cart, Billing, Receipt & Sales History
| Shopping Cart | Billing Confirmation | Generated Receipt | Sales History |
|---|---|---|---|
| ![Cart](docs/screenshots/06_shopping_cart.png) | ![Billing](docs/screenshots/07_billing_confirmation.png) | ![Receipt](docs/screenshots/08_generated_receipt.png) | ![Sales History](docs/screenshots/11_sales_history.png) |
