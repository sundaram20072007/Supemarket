# Sample Output & Application Screenshots

This document presents actual rendered Java Swing screenshots captured from the **Supermarket Management System** (`docs/screenshots/`).

1. **Login Screen**  
   ![Login Screen](screenshots/01_login_screen.png)  
   *Role-based sign-in window supporting Admin authentication and Cashier session entry.*

2. **Admin Dashboard**  
   ![Admin Dashboard](screenshots/02_admin_dashboard.png)  
   *Administrator home screen showing store KPIs, navigation modules, and live low-stock/out-of-stock alerts.*

3. **Cashier Dashboard**  
   ![Cashier Dashboard](screenshots/03_cashier_dashboard.png)  
   *Cashier POS dashboard summarizing available stock, active cart count, and personal sales metrics.*

4. **Product List**  
   ![Product List](screenshots/04_product_list.png)  
   *Complete product catalog displayed in a styled `JTable` with product classification, pricing, and expiry dates.*

5. **Product Search and Filter**  
   ![Product Search and Filter](screenshots/05_product_search_filter.png)  
   *Category dropdown (`Dairy Products`) and keyword filtering applied dynamically via `ItemListener`.*

6. **Shopping Cart**  
   ![Shopping Cart](screenshots/06_shopping_cart.png)  
   *Dual-pane browsing and shopping cart interface allowing quantity updates, item removal, and subtotal calculation.*

7. **Billing Confirmation**  
   ![Billing Confirmation](screenshots/07_billing_confirmation.png)  
   *Checkout screen displaying itemized totals, GST/discount calculation, and `JOptionPane` sale confirmation.*

8. **Generated Receipt**  
   ![Generated Receipt](screenshots/08_generated_receipt.png)  
   *Dedicated receipt window displaying Bill ID, cashier info, itemized lines, discount, GST, and final total.*

9. **Inventory Screen**  
   ![Inventory Screen](screenshots/09_inventory_screen.png)  
   *Inventory management table highlighting low-stock and out-of-stock items with restocking controls.*

10. **Low-Stock Alert**  
    ![Low-Stock Alert](screenshots/10_low_stock_alert.png)  
    *Filtered inventory view showing only items at or below the low-stock threshold (<= 5 units).*

11. **Sales History**  
    ![Sales History](screenshots/11_sales_history.png)  
    *Read-only sales audit screen showing completed bills and itemized line details on row selection.*

12. **Add Product**  
    ![Add Product](screenshots/12_add_product.png)  
    *Product Management form populated with new product details (`P121`) ready for validated insertion.*

13. **Update Product**  
    ![Update Product](screenshots/13_update_product.png)  
    *Existing product (`P101`) loaded into the edit form via `ListSelectionListener` for modification.*

14. **Remove Product**  
    ![Remove Product](screenshots/14_remove_product.png)  
    *Confirmation dialog shown before removing a selected product from the catalog and `products.txt`.*

15. **Insufficient Stock Error Dialog**  
    ![Error Dialog](screenshots/15_error_dialog.png)  
    *Custom `InsufficientStockException` caught and presented cleanly via `JOptionPane` when requested quantity exceeds stock.*
