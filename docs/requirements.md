# Software Requirements Specification (SRS)
## Supermarket Management System

**Course:** 22IT321 – Object Oriented Programming  
**Students:** Sundaram R (Reg. No: 2503917720521112), Sankarasubramanian A (Reg. No: 2503917720521096)  
**Technology Stack:** Java JDK 17+, Java Swing, Java AWT, Java Collections Framework, Java I/O, SwingWorker  
**Application Type:** Offline Desktop GUI Application  

---

## 1. Project Introduction

The **Supermarket Management System** is an offline Java Swing desktop application built using Object-Oriented Programming principles to streamline daily retail store operations. It replaces manual paper-based billing and stock tracking with a structured graphical interface supporting two user roles: **Admin** and **Cashier**.

---

## 2. System Actors

1. **Admin:** Store manager/administrator responsible for product catalog management, stock monitoring, restocking, reviewing low-stock and out-of-stock alerts, configuring billing GST/discounts, and auditing all completed sales records.
2. **Cashier:** Point-of-Sale (POS) operator responsible for browsing available products, searching/filtering items, managing the customer shopping cart, processing checkout with Cash/UPI/Card recording, generating receipts, and reviewing their own sales history.

---

## 3. Functional Requirements

### 3.1 Login Module
- Provide a Swing `JFrame` login window supporting **Admin** (`admin` / `admin123`) and **Cashier** (Cashier Name + Employee ID).
- Display validation errors via `JOptionPane`.
- Support logout from both dashboards, persisting data cleanly before returning to the login screen.

### 3.2 Product Management Module
- Maintain product fields: Product ID, Name, Category, Brand, Price, Available Quantity, Unit, and Expiry Date.
- Seed at least 15–20 sample products across 7 categories (`Fruits and Vegetables`, `Dairy Products`, `Beverages`, `Snacks`, `Groceries`, `Personal Care`, `Household Items`).
- Support Add, Update, Remove, View All, Search by Name/ID, and Filter by Category using `JTable`.
- Prevent duplicate Product IDs, empty required fields, and negative prices or quantities.

### 3.3 Inventory Management Module
- View current stock across all products.
- Update exact stock quantity or restock additional units.
- Automatically reduce stock immediately after successful billing.
- Identify and highlight low-stock items (<= 5 units) and out-of-stock items (0 units).
- Prevent selling products when requested quantity exceeds available stock.

### 3.4 Product Browsing and Shopping Cart
- Allow cashiers to browse products, search by name/ID, and filter by category.
- Display unit price and available stock clearly.
- Add selected quantities to the shopping cart, update cart item quantities, and remove items.
- Merge duplicate additions of the same product by updating quantity, while validating combined quantity against available stock.

### 3.5 Billing and Checkout Module
- Display Bill ID, Cashier Name, Date and Time, itemized lines, Subtotal, Discount, Taxable Amount, configurable GST (default 5.00%), and Final Total.
- Restrict bill-level discount and GST override to Admin (or via Admin Authorization override for Cashiers).
- Record payment method (`Cash`, `UPI`, `Card`) without real online payment gateway calls.
- Execute checkout in a thread-safe `SwingWorker`, update inventory, persist sales and itemized details, and display a formatted receipt window.

### 3.6 Sales History Module
- Cashiers can view their own completed bills and itemized bill details.
- Admins can view all sales, search by Bill ID, filter by date, and view total revenue and bill counts.
- Completed bills are read-only and cannot be deleted through the interface.

### 3.7 Admin Dashboard
- Display summary metrics: Total Products, Total Stock Units, Low Stock Count, Out-of-Stock Count, Total Sales, Total Bills.
- Display a live Low-Stock & Out-of-Stock alert table.
- Provide navigation buttons for Product Management, Inventory Management, Low Stock Products, Sales History, View All Products, and Logout.

---

## 4. Non-Functional Requirements

- **Usability:** Clean dark-green/white/light-grey retail UI with readable fonts, centered windows, and clear `JOptionPane` feedback.
- **Responsiveness:** File I/O persistence runs asynchronously via `SwingWorker` so the Swing Event Dispatch Thread never freezes.
- **Reliability & Concurrency:** Stock verification, stock reduction, and checkout methods use `synchronized` locking to prevent overselling or corrupted file writes.
- **Portability:** Built strictly with Java SE 17+ standard libraries (`javac` + `jar`), running offline on Windows, Linux, and macOS.
- **Maintainability:** Modular layered architecture (`ui` -> `service` -> `model` -> `util` + `exception`).

---

## 5. System Assumptions & Constraints

### Assumptions
- The application runs on a computer with Java JDK/JRE 17 or higher installed.
- Product prices are denominated in Indian Rupees (`Rs.`).
- Default GST rate is `5.00%` unless overridden by an authorized Admin during billing.

### Constraints
- Single-machine desktop application; no distributed or multi-terminal concurrency across a network.
- Local CSV/text-file storage (`data/products.txt`, `data/sales.txt`, `data/sales_details.txt`); no relational database (MySQL/PostgreSQL/SQLite).
- No online payment gateway integration; payment method (`Cash`, `UPI`, `Card`) is recorded as transaction metadata only.
- No cloud synchronization; stock accuracy depends on local data files.

---

## 6. Use Cases

### UC-01: Login
- **Use Case ID:** UC-01
- **Use Case Name:** Login
- **Actor:** Admin, Cashier
- **Preconditions:** Application is launched and `LoginFrame` is displayed.
- **Main Flow:**
  1. Actor selects role (`Admin` or `Cashier`).
  2. Admin enters `admin` / `admin123`, or Cashier enters Name and Employee ID.
  3. Actor clicks `Login`.
  4. System validates credentials and opens the respective Dashboard.
- **Alternate Flow:** If fields are empty or Admin credentials are incorrect, system displays an error dialog via `JOptionPane` and remains on `LoginFrame`.
- **Postconditions:** Authenticated user session is stored in `AppContext` and appropriate dashboard opens.

### UC-02: Browse Products
- **Use Case ID:** UC-02
- **Use Case Name:** Browse Products
- **Actor:** Cashier, Admin
- **Preconditions:** User is logged in and opens `ShoppingCartFrame` or `ProductManagementFrame`.
- **Main Flow:**
  1. System retrieves all products from `ProductService`.
  2. System populates the `JTable` with ID, Name, Category, Price, Stock, Unit, and Status.
- **Alternate Flow:** If no products exist, the table displays 0 rows.
- **Postconditions:** User can inspect current catalog and stock levels.

### UC-03: Search and Filter Products
- **Use Case ID:** UC-03
- **Use Case Name:** Search and Filter Products
- **Actor:** Cashier, Admin
- **Preconditions:** Product catalog window is open.
- **Main Flow:**
  1. Actor enters a product name or ID in the search box and/or selects a category from the dropdown.
  2. `ItemListener` or `ActionListener` invokes `ProductService.searchProducts(query, category)`.
  3. Table refreshes to show only matching products.
- **Alternate Flow:** If no product matches, an empty table is shown and actor can reset filters via `Show All`.
- **Postconditions:** Filtered product list is displayed.

### UC-04: Add Products to Cart
- **Use Case ID:** UC-04
- **Use Case Name:** Add Products to Cart
- **Actor:** Cashier
- **Preconditions:** Cashier is in `ShoppingCartFrame` and products are listed.
- **Main Flow:**
  1. Cashier selects a product row and enters quantity.
  2. Cashier clicks `Add to Cart`.
  3. `InventoryService.verifyStockAvailability()` validates stock.
  4. If product is new in cart, a `CartItem` is added; if already in cart, existing item quantity is incremented.
  5. Cart `JTable` and Subtotal update immediately.
- **Alternate Flow:** If no row is selected, quantity <= 0, product is out of stock, or combined quantity exceeds available stock, `InsufficientStockException` / `InvalidInputException` is caught and shown via `JOptionPane`.
- **Postconditions:** Valid `CartItem` exists in `AppContext.shoppingCart`.

### UC-05: Update Cart
- **Use Case ID:** UC-05
- **Use Case Name:** Update Cart
- **Actor:** Cashier
- **Preconditions:** Shopping cart contains at least one item.
- **Main Flow:**
  1. Cashier selects an item in the cart `JTable`.
  2. Cashier enters a new quantity and clicks `Update Qty`, or clicks `Remove Item` / `Clear Cart`.
  3. System validates new quantity against available stock and refreshes the cart table and subtotal.
- **Alternate Flow:** If new quantity exceeds available stock or is non-positive, an error message is shown and cart remains unchanged.
- **Postconditions:** Cart reflects updated quantities or removed items.

### UC-06: Checkout and Generate Bill
- **Use Case ID:** UC-06
- **Use Case Name:** Checkout and Generate Bill
- **Actor:** Cashier (or Admin override for discount)
- **Preconditions:** Shopping cart is non-empty.
- **Main Flow:**
  1. Cashier opens `BillingFrame`, reviews itemized table, selects payment method (`Cash`, `UPI`, `Card`), and optionally unlocks Admin discount.
  2. Cashier clicks `Confirm & Complete Sale` and confirms the summary dialog.
  3. `BillingService.checkoutAsync()` runs via `SwingWorker`, verifying stock, reducing inventory, generating unique Bill ID, and saving `products.txt`, `sales.txt`, and `sales_details.txt`.
  4. Cart is cleared and `ReceiptFrame` displays the generated receipt.
- **Alternate Flow:** If stock became insufficient, discount exceeds subtotal, or user cancels confirmation, sale is aborted without modifying inventory or sales files.
- **Postconditions:** Completed `Bill` is recorded and inventory is reduced.

### UC-07: Update Inventory
- **Use Case ID:** UC-07
- **Use Case Name:** Update Inventory
- **Actor:** System (automatically on checkout), Admin (manually)
- **Preconditions:** Valid product exists in `ProductService`.
- **Main Flow:**
  1. During checkout, `InventoryService.reduceStock()` deducts sold quantities inside a `synchronized` block.
  2. `FileManager.saveProducts()` persists updated stock levels to `data/products.txt`.
- **Alternate Flow:** If `InsufficientStockException` is thrown, no stock deduction occurs.
- **Postconditions:** Inventory quantities reflect the latest transaction.

### UC-08: View Sales History
- **Use Case ID:** UC-08
- **Use Case Name:** View Sales History
- **Actor:** Cashier, Admin
- **Preconditions:** User is logged in and opens `SalesHistoryFrame`.
- **Main Flow:**
  1. System loads completed bills (`all` for Admin, `cashier-specific` for Cashier) into `JTable`.
  2. Selecting a bill row triggers `ListSelectionListener` to load itemized `BillItem` lines in the lower table.
  3. User may click `View Receipt` to open `ReceiptFrame`.
- **Alternate Flow:** Searching for a non-existent Bill ID displays an informational message.
- **Postconditions:** Sales records and bill details are viewed without modification.

### UC-09: Admin Add Product
- **Use Case ID:** UC-09
- **Use Case Name:** Admin Add Product
- **Actor:** Admin
- **Preconditions:** Admin is logged in and opens `ProductManagementFrame`.
- **Main Flow:**
  1. Admin enters ID, Name, Category, Brand, Price, Quantity, Unit, and Expiry Date.
  2. Admin clicks `Add Product`.
  3. `ProductService.addProduct()` validates inputs, creates `GroceryProduct` or `PackagedProduct`, adds to list/map, and saves via `SwingWorker`.
- **Alternate Flow:** Duplicate Product ID throws `InvalidProductException`; negative price/qty or blank field throws `InvalidInputException`, displayed via `JOptionPane`.
- **Postconditions:** New product is saved and visible in catalog and inventory.

### UC-10: Admin Update Product
- **Use Case ID:** UC-10
- **Use Case Name:** Admin Update Product
- **Actor:** Admin
- **Preconditions:** Product exists and is selected in `ProductManagementFrame`.
- **Main Flow:**
  1. Admin selects a product row (`ListSelectionListener` populates fields).
  2. Admin edits fields and clicks `Update Product`.
  3. `ProductService.updateProduct()` validates and updates the product, persisting asynchronously.
- **Alternate Flow:** Invalid input or missing Product ID triggers an error dialog.
- **Postconditions:** Updated product details are persisted to `data/products.txt`.

### UC-11: Admin Remove Product
- **Use Case ID:** UC-11
- **Use Case Name:** Admin Remove Product
- **Actor:** Admin
- **Preconditions:** Product exists in catalog.
- **Main Flow:**
  1. Admin selects a product and clicks `Remove Product`.
  2. Admin confirms deletion in `JOptionPane`.
  3. `ProductService.removeProduct()` deletes the entry and saves asynchronously.
- **Alternate Flow:** Canceling the confirmation aborts removal; unknown ID shows an error dialog.
- **Postconditions:** Product is removed from catalog and `data/products.txt`.

### UC-12: Admin Manage Stock
- **Use Case ID:** UC-12
- **Use Case Name:** Admin Manage Stock
- **Actor:** Admin
- **Preconditions:** Admin opens `InventoryFrame`.
- **Main Flow:**
  1. Admin filters by `All Products`, `Low Stock (<= 5)`, or `Out of Stock (0)`.
  2. Admin selects a product row, enters restock units or exact quantity, and clicks `Restock (+Qty)` or `Set Exact Qty`.
  3. `InventoryService` updates quantity in a `synchronized` method and saves via `SwingWorker`.
- **Alternate Flow:** Negative quantity or non-positive restock throws `InvalidInputException`.
- **Postconditions:** Updated stock status and quantity are reflected across all dashboards.

### UC-13: Admin View Sales
- **Use Case ID:** UC-13
- **Use Case Name:** Admin View Sales
- **Actor:** Admin
- **Preconditions:** Admin opens `SalesHistoryFrame`.
- **Main Flow:**
  1. System displays all completed bills, total bill count, and total sales revenue.
  2. Admin searches by Bill ID or filters by Date (`YYYY-MM-DD`).
  3. Admin inspects itemized details or opens the receipt view.
- **Alternate Flow:** No matching date or Bill ID shows empty table and notification.
- **Postconditions:** Admin audits store sales without altering historical records.
