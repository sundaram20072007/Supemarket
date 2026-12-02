# UML Class Diagram — Supermarket Management System

```mermaid
classDiagram
    direction TB

    class User {
        <<abstract>>
        -String username
        -String fullName
        +User(String username, String fullName)
        +getUsername() String
        +setUsername(String) void
        +getFullName() String
        +setFullName(String) void
        +getRole()* String
        +getDisplayLabel()* String
    }

    class Admin {
        -String accessLevel
        +Admin(String username, String fullName)
        +getAccessLevel() String
        +setAccessLevel(String) void
        +getRole() String
        +getDisplayLabel() String
    }

    class Cashier {
        -String employeeId
        +Cashier(String employeeId, String fullName)
        +getEmployeeId() String
        +setEmployeeId(String) void
        +getRole() String
        +getDisplayLabel() String
    }

    class Product {
        <<abstract>>
        +int LOW_STOCK_THRESHOLD
        -String productId
        -String name
        -String category
        -String brand
        -double price
        -int quantity
        -String unit
        -String expiryDate
        +isLowStock() boolean
        +isOutOfStock() boolean
        +getStockStatus() String
        +getUnitPrice()* double
        +getProductType()* String
    }

    class GroceryProduct {
        -boolean perishable
        +isPerishable() boolean
        +setPerishable(boolean) void
        +getUnitPrice() double
        +getProductType() String
    }

    class PackagedProduct {
        -String packagingType
        +getPackagingType() String
        +setPackagingType(String) void
        +getUnitPrice() double
        +getProductType() String
    }

    class Billable {
        <<interface>>
        +calculateTotal() double
    }

    class CartItem {
        -Product product
        -int quantity
        +getProduct() Product
        +getQuantity() int
        +setQuantity(int) void
        +getUnitPrice() double
        +calculateTotal() double
    }

    class BillItem {
        -String billId
        -String productId
        -String productName
        -int quantity
        -double unitPrice
        -double itemTotal
        +calculateTotal() double
    }

    class Bill {
        -String billId
        -String cashierName
        -String dateTime
        -double subtotal
        -double discount
        -double gstRate
        -double gstAmount
        -double finalTotal
        -String paymentMethod
        -List~BillItem~ items
        +addItem(BillItem) void
        +calculateTotal() double
    }

    class ProductService {
        -FileManager fileManager
        -ArrayList~Product~ productList
        -HashMap~String, Product~ productMap
        -Set~String~ categories
        +addProduct(...) void
        +updateProduct(...) void
        +removeProduct(String) void
        +searchProducts(String) List~Product~
        +searchProducts(String, String) List~Product~
        +saveProductsInBackground(...) void
    }

    class InventoryService {
        -ProductService productService
        -FileManager fileManager
        +verifyStockAvailability(String, int) void
        +reduceStock(String, int) void
        +restockProduct(String, int) void
        +updateStockQuantity(String, int) void
        +getLowStockProducts() List~Product~
        +getOutOfStockProducts() List~Product~
        +saveInventoryInBackground(...) void
    }

    class BillingService {
        -InventoryService inventoryService
        -ProductService productService
        -FileManager fileManager
        -HashMap~String, Bill~ billMap
        -double gstRate
        +calculateTotal(int, double) double
        +calculateTotal(int, double, double) double
        +processCheckout(...) Bill
        +checkoutAsync(...) void
        +searchByBillId(String) Bill
        +getBillsByDate(String) List~Bill~
    }

    class FileManager {
        -File dataDir
        -File productsFile
        -File salesFile
        -File salesDetailsFile
        +loadProducts() List~Product~
        +saveProducts(List~Product~) void
        +loadSales() Map~String, Bill~
        +saveSales(Map~String, Bill~) void
    }

    class AppContext {
        -FileManager fileManager
        -ProductService productService
        -InventoryService inventoryService
        -BillingService billingService
        -ArrayList~CartItem~ shoppingCart
        -User currentUser
    }

    User <|-- Admin
    User <|-- Cashier
    Product <|-- GroceryProduct
    Product <|-- PackagedProduct

    Billable <|.. CartItem
    Billable <|.. BillItem
    Billable <|.. Bill

    CartItem "0..*" --> "1" Product : references
    Bill "1" *-- "1..*" BillItem : contains

    ProductService "1" o-- "0..*" Product : manages
    ProductService --> FileManager : persists via
    InventoryService --> ProductService : queries/updates
    InventoryService --> FileManager : saves via
    BillingService --> InventoryService : verifies/reduces stock
    BillingService --> ProductService : reads products
    BillingService --> FileManager : persists bills
    BillingService "1" o-- "0..*" Bill : tracks

    AppContext --> FileManager
    AppContext --> ProductService
    AppContext --> InventoryService
    AppContext --> BillingService
    AppContext --> User
    AppContext "1" o-- "0..*" CartItem : holds cart
```
