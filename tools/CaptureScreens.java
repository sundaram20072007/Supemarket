import com.supermarket.model.Admin;
import com.supermarket.model.Bill;
import com.supermarket.model.CartItem;
import com.supermarket.model.Cashier;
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

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders actual Java Swing application frames and real JOptionPane dialogs
 * into PNG screenshots under docs/screenshots/ without altering production data.
 */
public class CaptureScreens {
    private static final File SCREENSHOT_DIR = new File("docs/screenshots");

    public static void main(String[] args) throws Exception {
        if (!SCREENSHOT_DIR.exists()) {
            SCREENSHOT_DIR.mkdirs();
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeAndWait(() -> {
            try {
                captureAll();
                System.out.println("All 15 screenshots captured in " + SCREENSHOT_DIR.getPath());
            } catch (Exception e) {
                e.printStackTrace();
                System.exit(1);
            }
        });
    }

    private static void captureAll() throws Exception {
        AppContext ctx = new AppContext();

        // 1. Login Screen
        LoginFrame login = new LoginFrame(ctx);
        captureFrame(login, "01_login_screen.png");
        login.dispose();

        // 2. Admin Dashboard
        ctx.setCurrentUser(new Admin("admin", "Store Administrator"));
        AdminDashboardFrame adminDash = new AdminDashboardFrame(ctx);
        captureFrame(adminDash, "02_admin_dashboard.png");
        adminDash.dispose();

        // 3. Cashier Dashboard (with sample cart items)
        ctx.setCurrentUser(new Cashier("EMP101", "Rahul Sharma"));
        ctx.getShoppingCart().add(new CartItem(ctx.getProductService().getProductById("P101"), 2));
        ctx.getShoppingCart().add(new CartItem(ctx.getProductService().getProductById("P104"), 1));
        ctx.getShoppingCart().add(new CartItem(ctx.getProductService().getProductById("P110"), 3));

        CashierDashboardFrame cashierDash = new CashierDashboardFrame(ctx);
        captureFrame(cashierDash, "03_cashier_dashboard.png");
        cashierDash.dispose();

        // 4. Product List (Admin)
        ctx.setCurrentUser(new Admin("admin", "Store Administrator"));
        ProductManagementFrame prodList = new ProductManagementFrame(ctx, null);
        captureFrame(prodList, "04_product_list.png");

        // 5. Product Search / Filter
        @SuppressWarnings("rawtypes")
        List<JComboBox> combos = findAll(prodList.getContentPane(), JComboBox.class);
        if (combos.size() >= 3) {
            combos.get(2).setSelectedItem("Dairy Products");
        }
        captureFrame(prodList, "05_product_search_filter.png");
        prodList.dispose();

        // 6. Shopping Cart
        ctx.setCurrentUser(new Cashier("EMP101", "Rahul Sharma"));
        ShoppingCartFrame cartFrame = new ShoppingCartFrame(ctx, null);
        List<JTable> cartTables = findAll(cartFrame.getContentPane(), JTable.class);
        if (!cartTables.isEmpty() && cartTables.get(0).getRowCount() > 0) {
            cartTables.get(0).setRowSelectionInterval(0, 0);
        }
        captureFrame(cartFrame, "06_shopping_cart.png");

        // 7. Billing Confirmation
        BillingFrame billingFrame = new BillingFrame(ctx, null);
        String confirmMsg = "Confirm Checkout?\n\nCashier: Rahul Sharma [EMP101]\nItems: 3\nSubtotal: Rs. 280.00\nDiscount: Rs. 0.00\nTaxable: Rs. 280.00\nGST: Rs. 14.00 (5.00%)\nFinal Total: Rs. 294.00\nPayment: Cash";
        JOptionPane confirmPane = new JOptionPane(confirmMsg, JOptionPane.QUESTION_MESSAGE, JOptionPane.YES_NO_OPTION);
        captureFrameWithDialog(billingFrame, confirmPane, "Confirm Sale", "07_billing_confirmation.png");
        billingFrame.dispose();

        // 8. Generated Receipt
        Bill sampleBill = ctx.getBillingService().getAllBills().get(0);
        ReceiptFrame receiptFrame = new ReceiptFrame(sampleBill);
        captureFrame(receiptFrame, "08_generated_receipt.png");
        receiptFrame.dispose();

        // 9. Inventory Screen (All Products)
        ctx.setCurrentUser(new Admin("admin", "Store Administrator"));
        InventoryFrame invAll = new InventoryFrame(ctx, "All Products", null);
        captureFrame(invAll, "09_inventory_screen.png");
        invAll.dispose();

        // 10. Low Stock Alert
        InventoryFrame invLow = new InventoryFrame(ctx, "Low Stock (<= 5)", null);
        captureFrame(invLow, "10_low_stock_alert.png");
        invLow.dispose();

        // 11. Sales History
        SalesHistoryFrame salesFrame = new SalesHistoryFrame(ctx, null);
        List<JTable> salesTables = findAll(salesFrame.getContentPane(), JTable.class);
        if (!salesTables.isEmpty() && salesTables.get(0).getRowCount() > 0) {
            salesTables.get(0).setRowSelectionInterval(0, 0);
        }
        captureFrame(salesFrame, "11_sales_history.png");
        salesFrame.dispose();

        // 12. Add Product
        ProductManagementFrame addProdFrame = new ProductManagementFrame(ctx, null);
        List<JTextField> addFields = findAll(addProdFrame.getContentPane(), JTextField.class);
        if (addFields.size() >= 6) {
            addFields.get(0).setText("P121");
            addFields.get(1).setText("Amul Paneer Fresh");
            addFields.get(2).setText("Amul");
            addFields.get(3).setText("90.00");
            addFields.get(4).setText("25");
        }
        captureFrame(addProdFrame, "12_add_product.png");
        addProdFrame.dispose();

        // 13. Update Product
        ProductManagementFrame updProdFrame = new ProductManagementFrame(ctx, null);
        List<JTable> updTables = findAll(updProdFrame.getContentPane(), JTable.class);
        if (!updTables.isEmpty() && updTables.get(0).getRowCount() > 0) {
            updTables.get(0).setRowSelectionInterval(0, 0);
        }
        captureFrame(updProdFrame, "13_update_product.png");

        // 14. Remove Product Confirmation
        JOptionPane removePane = new JOptionPane(
                "Are you sure you want to remove product 'P101'?",
                JOptionPane.QUESTION_MESSAGE,
                JOptionPane.YES_NO_OPTION);
        captureFrameWithDialog(updProdFrame, removePane, "Confirm Removal", "14_remove_product.png");
        updProdFrame.dispose();

        // 15. Error Dialog for Insufficient Stock
        JOptionPane errorPane = new JOptionPane(
                "Insufficient stock for Nestle A+ Curd. Available: 4, Requested: 10",
                JOptionPane.ERROR_MESSAGE);
        captureFrameWithDialog(cartFrame, errorPane, "Cart Error", "15_error_dialog.png");
        cartFrame.dispose();
    }

    private static void layoutRecursively(Component comp) {
        comp.doLayout();
        if (comp instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }

    private static void captureFrame(JFrame frame, String filename) throws Exception {
        frame.addNotify();
        frame.validate();
        layoutRecursively(frame);

        int w = frame.getWidth();
        int h = frame.getHeight();
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);
        frame.getContentPane().setSize(w, h);
        frame.getContentPane().doLayout();
        layoutRecursively(frame.getContentPane());
        frame.getContentPane().printAll(g2);
        g2.dispose();

        ImageIO.write(img, "png", new File(SCREENSHOT_DIR, filename));
    }

    private static void captureFrameWithDialog(JFrame frame, JOptionPane optionPane,
                                               String dialogTitle, String filename) throws Exception {
        frame.addNotify();
        frame.validate();
        frame.getContentPane().setSize(frame.getWidth(), frame.getHeight());
        layoutRecursively(frame.getContentPane());

        int w = frame.getWidth();
        int h = frame.getHeight();
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);
        frame.getContentPane().printAll(g2);

        // Subtle modal backdrop
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, w, h);
        g2.setComposite(AlphaComposite.SrcOver);

        // Wrap JOptionPane with a clean Swing title bar panel
        JPanel dialogWrapper = new JPanel(new java.awt.BorderLayout());
        dialogWrapper.setBorder(BorderFactory.createLineBorder(new Color(80, 90, 85), 2));
        javax.swing.JLabel titleBar = new javax.swing.JLabel("  " + dialogTitle);
        titleBar.setOpaque(true);
        titleBar.setBackground(new Color(27, 94, 32));
        titleBar.setForeground(Color.WHITE);
        titleBar.setPreferredSize(new Dimension(100, 28));
        dialogWrapper.add(titleBar, java.awt.BorderLayout.NORTH);
        dialogWrapper.add(optionPane, java.awt.BorderLayout.CENTER);
        dialogWrapper.addNotify();
        Dimension pref = dialogWrapper.getPreferredSize();
        int dw = Math.max(pref.width, 360);
        int dh = pref.height;
        dialogWrapper.setSize(dw, dh);
        layoutRecursively(dialogWrapper);

        int dx = (w - dw) / 2;
        int dy = (h - dh) / 2;
        g2.translate(dx, dy);
        dialogWrapper.printAll(g2);
        g2.dispose();

        ImageIO.write(img, "png", new File(SCREENSHOT_DIR, filename));
    }

    @SuppressWarnings("unchecked")
    private static <T extends Component> List<T> findAll(Container root, Class<T> type) {
        List<T> found = new ArrayList<>();
        for (Component c : root.getComponents()) {
            if (type.isInstance(c)) {
                found.add((T) c);
            }
            if (c instanceof Container childContainer) {
                found.addAll(findAll(childContainer, type));
            }
        }
        return found;
    }
}
