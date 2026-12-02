import com.supermarket.exception.InsufficientStockException;
import com.supermarket.exception.InvalidInputException;
import com.supermarket.exception.InvalidProductException;
import com.supermarket.model.Admin;
import com.supermarket.model.Bill;
import com.supermarket.model.CartItem;
import com.supermarket.model.Cashier;
import com.supermarket.model.Product;
import com.supermarket.service.BillingService;
import com.supermarket.service.InventoryService;
import com.supermarket.service.ProductService;
import com.supermarket.ui.AdminDashboardFrame;
import com.supermarket.ui.AppContext;
import com.supermarket.ui.BillingFrame;
import com.supermarket.ui.CashierDashboardFrame;
import com.supermarket.ui.InventoryFrame;
import com.supermarket.ui.LoginFrame;
import com.supermarket.ui.ProductManagementFrame;
import com.supermarket.ui.ReceiptFrame;
import com.supermarket.ui.SalesHistoryFrame;
import com.supermarket.ui.ShoppingCartFrame;

import javax.swing.SwingUtilities;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Automated verification suite testing all business logic, exception handling,
 * persistence across restarts, and Swing GUI frame initialization.
 */
public class SystemVerificationTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name);
        }
    }

    public static void main(String[] args) throws Exception {
        // Backup existing data files before running destructive tests
        Path dataDir = Path.of("data");
        Path backupDir = Path.of("out", "test_backup");
        Files.createDirectories(backupDir);
        String[] dataFiles = {"products.txt", "sales.txt", "sales_details.txt"};
        for (String name : dataFiles) {
            Path src = dataDir.resolve(name);
            if (Files.exists(src)) {
                Files.copy(src, backupDir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
        }

        try {
            runFunctionalTests();
            runGuiSmokeTests();
        } finally {
            // Restore original clean seed data
            for (String name : dataFiles) {
                Path bak = backupDir.resolve(name);
                if (Files.exists(bak)) {
                    Files.copy(bak, dataDir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }

        System.out.println("\n=== TEST SUMMARY ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runFunctionalTests() throws Exception {
        AppContext ctx = new AppContext();
        ProductService ps = ctx.getProductService();
        InventoryService is = ctx.getInventoryService();
        BillingService bs = ctx.getBillingService();

        // 1. Login model & role polymorphism tests
        Admin admin = new Admin("admin", "Store Administrator");
        Cashier cashier = new Cashier("EMP105", "Arun Kumar");
        check("Admin role is ADMIN", "ADMIN".equals(admin.getRole()));
        check("Cashier role is CASHIER", "CASHIER".equals(cashier.getRole()));
        check("Login constant username matches admin", "admin".equals(LoginFrame.ADMIN_USERNAME));
        check("Login constant password matches admin123", "admin123".equals(LoginFrame.ADMIN_PASSWORD));

        // 2. Seeded products check
        check("Seeded at least 20 products", ps.getAllProducts().size() >= 20);
        check("Has low-stock products (<=5)", !is.getLowStockProducts().isEmpty());
        check("Has out-of-stock product (0)", !is.getOutOfStockProducts().isEmpty());

        // 3. Product CRUD + Validation tests
        ps.addProduct("P999", "Test Honey", "Groceries", "Dabur", 220.00, 15, "Bottle", "2028-01-01");
        check("Add new product P999", ps.getProductById("P999") != null);

        boolean dupCaught = false;
        try {
            ps.addProduct("P999", "Dup Honey", "Groceries", "Dabur", 220.00, 15, "Bottle", "2028-01-01");
        } catch (InvalidProductException e) {
            dupCaught = true;
        }
        check("Duplicate product ID throws InvalidProductException", dupCaught);

        boolean negPriceCaught = false;
        try {
            ps.addProduct("P998", "Bad Price", "Snacks", "Brand", -10.0, 5, "Packet", "2027-01-01");
        } catch (InvalidInputException e) {
            negPriceCaught = true;
        }
        check("Negative price throws InvalidInputException", negPriceCaught);

        boolean negQtyCaught = false;
        try {
            ps.addProduct("P997", "Bad Qty", "Snacks", "Brand", 10.0, -3, "Packet", "2027-01-01");
        } catch (InvalidInputException e) {
            negQtyCaught = true;
        }
        check("Negative quantity throws InvalidInputException", negQtyCaught);

        ps.updateProduct("P999", "Test Organic Honey", "Groceries", "Dabur", 250.00, 20, "Bottle", "2028-06-01");
        Product updatedP999 = ps.getProductById("P999");
        check("Update product P999 reflects new price and qty",
                updatedP999 != null && updatedP999.getPrice() == 250.00 && updatedP999.getQuantity() == 20);

        check("Search by name/ID returns P999", ps.searchProducts("Organic Honey").size() == 1);
        check("Filter by category Dairy Products returns >= 3", ps.searchProducts("", "Dairy Products").size() >= 3);

        ps.saveProductsNow();

        // 4. Cart & Stock validation tests
        boolean outOfStockCaught = false;
        try {
            is.verifyStockAvailability("P116", 1); // P116 has 0 stock
        } catch (InsufficientStockException e) {
            outOfStockCaught = true;
        }
        check("Out-of-stock product P116 throws InsufficientStockException", outOfStockCaught);

        boolean overStockCaught = false;
        try {
            is.verifyStockAvailability("P103", 10); // P103 has 4 stock
        } catch (InsufficientStockException e) {
            overStockCaught = true;
        }
        check("Exceeding stock throws InsufficientStockException", overStockCaught);

        // 5. Overloaded billing calculations
        check("Overloaded calculateTotal(3, 50.0) == 150.0", bs.calculateTotal(3, 50.0) == 150.0);
        check("Overloaded calculateTotal(3, 50.0, 20.0) == 130.0", bs.calculateTotal(3, 50.0, 20.0) == 130.0);

        // 6. Billing checkout + stock reduction + sales persistence
        int beforeQty = ps.getProductById("P999").getQuantity();
        List<CartItem> cart = new ArrayList<>();
        cart.add(new CartItem(ps.getProductById("P999"), 2)); // 2 * 250 = 500
        cart.add(new CartItem(ps.getProductById("P110"), 5)); // 5 * 20 = 100 -> Subtotal = 600

        Bill bill = bs.processCheckout(cart, cashier.getDisplayLabel(), 50.00, 5.00, "Card");
        bs.saveAllNow();

        check("Generated Bill ID starts with BILL", bill.getBillId().startsWith("BILL"));
        check("Subtotal == 600.00", Math.abs(bill.getSubtotal() - 600.00) < 0.01);
        check("Discount == 50.00", Math.abs(bill.getDiscount() - 50.00) < 0.01);
        check("GST (5% of 550) == 27.50", Math.abs(bill.getGstAmount() - 27.50) < 0.01);
        check("Final total == 577.50", Math.abs(bill.getFinalTotal() - 577.50) < 0.01);
        check("Stock reduced for P999 after billing", ps.getProductById("P999").getQuantity() == beforeQty - 2);

        // 7. Restock test
        is.restockProduct("P116", 12);
        check("Restock P116 from 0 to 12", ps.getProductById("P116").getQuantity() == 12);
        bs.saveAllNow();

        // 8. Persistence across simulated restart (fresh AppContext)
        AppContext restarted = new AppContext();
        Bill reloadedBill = restarted.getBillingService().searchByBillId(bill.getBillId());
        check("Bill persists after restart", reloadedBill != null && reloadedBill.getItems().size() == 2);
        check("Updated stock persists after restart",
                restarted.getProductService().getProductById("P999").getQuantity() == beforeQty - 2);
        check("Restocked P116 persists after restart",
                restarted.getProductService().getProductById("P116").getQuantity() == 12);

        // 9. Remove product test
        restarted.getProductService().removeProduct("P999");
        check("Remove product P999", restarted.getProductService().getProductById("P999") == null);
    }

    private static void runGuiSmokeTests() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AppContext ctx = new AppContext();
            ctx.setCurrentUser(new Admin("admin", "Store Administrator"));

            LoginFrame login = new LoginFrame(ctx);
            AdminDashboardFrame adminDash = new AdminDashboardFrame(ctx);
            ProductManagementFrame prodMgmt = new ProductManagementFrame(ctx, null);
            InventoryFrame invFrame = new InventoryFrame(ctx, "All Products", null);
            SalesHistoryFrame salesAdmin = new SalesHistoryFrame(ctx, null);

            ctx.setCurrentUser(new Cashier("EMP101", "Rahul Sharma"));
            ctx.getShoppingCart().add(new CartItem(ctx.getProductService().getProductById("P101"), 2));

            CashierDashboardFrame cashierDash = new CashierDashboardFrame(ctx);
            ShoppingCartFrame cartFrame = new ShoppingCartFrame(ctx, null);
            BillingFrame billingFrame = new BillingFrame(ctx, null);
            ReceiptFrame receiptFrame = new ReceiptFrame(ctx.getBillingService().getAllBills().get(0));

            check("LoginFrame created", login.getContentPane().getComponentCount() > 0);
            check("AdminDashboardFrame created", adminDash.getContentPane().getComponentCount() > 0);
            check("CashierDashboardFrame created", cashierDash.getContentPane().getComponentCount() > 0);
            check("ProductManagementFrame created", prodMgmt.getContentPane().getComponentCount() > 0);
            check("InventoryFrame created", invFrame.getContentPane().getComponentCount() > 0);
            check("ShoppingCartFrame created", cartFrame.getContentPane().getComponentCount() > 0);
            check("BillingFrame created", billingFrame.getContentPane().getComponentCount() > 0);
            check("ReceiptFrame created", receiptFrame.getContentPane().getComponentCount() > 0);
            check("SalesHistoryFrame created", salesAdmin.getContentPane().getComponentCount() > 0);

            login.dispose();
            adminDash.dispose();
            prodMgmt.dispose();
            invFrame.dispose();
            salesAdmin.dispose();
            cashierDash.dispose();
            cartFrame.dispose();
            billingFrame.dispose();
            receiptFrame.dispose();
        });
    }
}
