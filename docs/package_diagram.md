# Package & Dependency Diagram — Supermarket Management System

```mermaid
flowchart LR
    Main["com.supermarket<br/>(Main)"]
    UI["com.supermarket.ui<br/>(LoginFrame, Dashboards, ProductManagementFrame,<br/>InventoryFrame, ShoppingCartFrame, BillingFrame,<br/>ReceiptFrame, SalesHistoryFrame, AppContext, UITheme)"]
    Service["com.supermarket.service<br/>(ProductService, InventoryService, BillingService)"]
    Model["com.supermarket.model<br/>(User, Admin, Cashier, Product, GroceryProduct,<br/>PackagedProduct, Billable, CartItem, Bill, BillItem)"]
    Util["com.supermarket.util<br/>(FileManager)"]
    Ex["com.supermarket.exception<br/>(InvalidProductException, InsufficientStockException,<br/>InvalidInputException)"]
    Data[("data/<br/>products.txt<br/>sales.txt<br/>sales_details.txt")]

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
