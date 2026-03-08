import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class ShopGUI {

    private Cart cart = new Cart();
    private FirebaseDB db;
    private String userEmail;
    private boolean isAdmin;
    private Product[] products;

    private DefaultListModel<String> cartModel = new DefaultListModel<>();
    private JLabel totalLabel = new JLabel("Total: KSh 0.00");
    private JLabel statusLabel = new JLabel("Welcome to JavaShop!");
    private JFrame frame;

    public ShopGUI(FirebaseDB db, String userEmail, boolean isAdmin) {
        this.db = db;
        this.userEmail = userEmail;
        this.isAdmin = isAdmin;

        // Load products from Firestore
        List<Product> productList = db.loadProducts();
        products = productList.toArray(new Product[0]);

        frame = new JFrame("JavaShop 🛒" + (isAdmin ? " — Admin" : ""));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(950, 620);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // ── TOP BAR ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(isAdmin ? new Color(180, 30, 30) : new Color(30, 39, 97));
        topBar.setPreferredSize(new Dimension(950, 55));
        topBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel(isAdmin ? "⚙  JavaShop Admin" : "🛒  JavaShop");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topRight.setOpaque(false);

        JLabel userLabel = new JLabel("👤 " + userEmail);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(new Color(202, 220, 252));
        topRight.add(userLabel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(255, 255, 255, 40));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(true);
        logoutBtn.setOpaque(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            frame.dispose();
            new LoginScreen();
        });
        topRight.add(logoutBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(topRight, BorderLayout.EAST);

        if (isAdmin) {
            buildAdminView();
        } else {
            buildUserView();
        }

        frame.add(topBar, BorderLayout.NORTH);
        frame.setVisible(true);
    }

    // ─────────────────────────────────────────────────────────
    // ADMIN VIEW
    // ─────────────────────────────────────────────────────────
    private void buildAdminView() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 0));
        mainPanel.setBackground(new Color(245, 247, 255));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // ── Left: current products list ───────────────────────
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 230), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel listTitle = new JLabel("Current Products in Firebase");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        listTitle.setForeground(new Color(180, 30, 30));
        listTitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        DefaultListModel<String> productListModel = new DefaultListModel<>();
        for (Product p : products) {
            productListModel.addElement(p.getId() + ".  " + p.getName()
                + "   —   KSh " + String.format("%.2f", p.getPrice()));
        }

        JList<String> productJList = new JList<>(productListModel);
        productJList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productJList.setFixedCellHeight(40);
        productJList.setBackground(Color.WHITE);
        productJList.setSelectionBackground(new Color(255, 220, 220));
        productJList.setBorder(new EmptyBorder(5, 8, 5, 8));

        JScrollPane listScroll = new JScrollPane(productJList);
        listScroll.setBorder(new LineBorder(new Color(220, 220, 230), 1));

        JButton removeProductBtn = createButton(
            "🗑  Remove Selected Product", new Color(231, 76, 60), Color.WHITE);
        removeProductBtn.setPreferredSize(new Dimension(0, 40));
        removeProductBtn.addActionListener(e -> {
            String selected = productJList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(frame, "Select a product to remove.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(frame,
                "Remove this product from Firebase?\n" + selected,
                "Confirm Remove", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                int id = Integer.parseInt(selected.split("\\.")[0].trim());
                new Thread(() -> {
                    boolean ok = db.removeProduct(id);
                    SwingUtilities.invokeLater(() -> {
                        if (ok) {
                            productListModel.removeElement(selected);
                            setStatus("✓ Product removed from Firebase.");
                        } else {
                            setStatus("✗ Failed to remove product.");
                        }
                    });
                }).start();
            }
        });

        leftPanel.add(listTitle, BorderLayout.NORTH);
        leftPanel.add(listScroll, BorderLayout.CENTER);
        leftPanel.add(removeProductBtn, BorderLayout.SOUTH);

        // ── Right: add new product form ───────────────────────
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 230), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        rightPanel.setPreferredSize(new Dimension(340, 0));

        JLabel formTitle = new JLabel("Add New Product");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        formTitle.setForeground(new Color(180, 30, 30));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameL = new JLabel("Product Name:");
        nameL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameL.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        nameField.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 220), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel priceL = new JLabel("Price (KSh):");
        priceL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        priceL.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField priceField = new JTextField();
        priceField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        priceField.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 220), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        priceField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel formStatus = new JLabel(" ");
        formStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addBtn = createButton("+ Add Product to Firebase",
            new Color(180, 30, 30), Color.WHITE);
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();

            if (name.isEmpty() || priceText.isEmpty()) {
                formStatus.setForeground(new Color(231, 76, 60));
                formStatus.setText("✗ Fill in all fields.");
                return;
            }
            try {
                double price = Double.parseDouble(priceText);
                int id = (int)(System.currentTimeMillis() % 10000);
                addBtn.setText("Saving...");
                addBtn.setEnabled(false);

                new Thread(() -> {
                    boolean ok = db.addProduct(id, name, price);
                    SwingUtilities.invokeLater(() -> {
                        addBtn.setText("+ Add Product to Firebase");
                        addBtn.setEnabled(true);
                        if (ok) {
                            productListModel.addElement(id + ".  "
                                + name + "   —   KSh "
                                + String.format("%.2f", price));
                            formStatus.setForeground(new Color(46, 204, 113));
                            formStatus.setText("✓ " + name + " added!");
                            nameField.setText("");
                            priceField.setText("");
                        } else {
                            formStatus.setForeground(new Color(231, 76, 60));
                            formStatus.setText("✗ Failed. Check connection.");
                        }
                    });
                }).start();
            } catch (NumberFormatException ex) {
                formStatus.setForeground(new Color(231, 76, 60));
                formStatus.setText("✗ Enter a valid price.");
            }
        });

        rightPanel.add(formTitle);
        rightPanel.add(Box.createVerticalStrut(20));
        rightPanel.add(nameL);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(nameField);
        rightPanel.add(Box.createVerticalStrut(14));
        rightPanel.add(priceL);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(priceField);
        rightPanel.add(Box.createVerticalStrut(14));
        rightPanel.add(formStatus);
        rightPanel.add(Box.createVerticalStrut(14));
        rightPanel.add(addBtn);

        mainPanel.add(leftPanel, BorderLayout.CENTER);
        mainPanel.add(rightPanel, BorderLayout.EAST);

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(230, 240, 255));
        statusBar.setBorder(new EmptyBorder(6, 15, 6, 15));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(80, 80, 120));
        statusBar.add(statusLabel, BorderLayout.WEST);

        frame.add(mainPanel, BorderLayout.CENTER);
        frame.add(statusBar, BorderLayout.SOUTH);
    }

    // ─────────────────────────────────────────────────────────
    // USER VIEW
    // ─────────────────────────────────────────────────────────
    private void buildUserView() {
        if (products.length == 0) {
            JPanel emptyPanel = new JPanel(new BorderLayout());
            emptyPanel.setBackground(Color.WHITE);
            JLabel emptyLabel = new JLabel("No products available. Please check back later.", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            emptyLabel.setForeground(new Color(150, 150, 170));
            emptyPanel.add(emptyLabel, BorderLayout.CENTER);
            frame.add(emptyPanel, BorderLayout.CENTER);
            return;
        }

        // ── Left: products ────────────────────────────────────
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 0, 1, new Color(220, 220, 230)),
            new EmptyBorder(15, 15, 15, 15)
        ));
        leftPanel.setPreferredSize(new Dimension(440, 620));

        JLabel productsTitle = new JLabel("Available Products");
        productsTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        productsTitle.setForeground(new Color(30, 39, 97));
        productsTitle.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel productsPanel = new JPanel();
        productsPanel.setLayout(new BoxLayout(productsPanel, BoxLayout.Y_AXIS));
        productsPanel.setBackground(Color.WHITE);

        for (Product p : products) {
            productsPanel.add(createProductCard(p));
            productsPanel.add(Box.createVerticalStrut(8));
        }

        JScrollPane productScroll = new JScrollPane(productsPanel);
        productScroll.setBorder(null);
        productScroll.getViewport().setBackground(Color.WHITE);

        leftPanel.add(productsTitle, BorderLayout.NORTH);
        leftPanel.add(productScroll, BorderLayout.CENTER);

        // ── Right: cart ───────────────────────────────────────
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(245, 247, 255));
        rightPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel cartTitle = new JLabel("🛒  Your Cart");
        cartTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cartTitle.setForeground(new Color(30, 39, 97));
        cartTitle.setBorder(new EmptyBorder(0, 0, 12, 0));

        JList<String> cartList = new JList<>(cartModel);
        cartList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cartList.setBackground(Color.WHITE);
        cartList.setSelectionBackground(new Color(202, 220, 252));
        cartList.setFixedCellHeight(38);
        cartList.setBorder(new EmptyBorder(5, 8, 5, 8));

        JScrollPane cartScroll = new JScrollPane(cartList);
        cartScroll.setBorder(new LineBorder(new Color(220, 220, 230), 1));

        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(100, 120, 180));
        statusLabel.setBorder(new EmptyBorder(6, 0, 0, 0));

        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBackground(new Color(245, 247, 255));
        totalPanel.setBorder(new EmptyBorder(10, 0, 8, 0));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(new Color(30, 39, 97));
        totalPanel.add(totalLabel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBackground(new Color(245, 247, 255));
        btnPanel.setBorder(new EmptyBorder(0, 0, 8, 0));

        JButton removeBtn = createButton("Remove Selected", new Color(231, 76, 60), Color.WHITE);
        JButton clearBtn = createButton("Clear Cart", new Color(150, 150, 170), Color.WHITE);

        removeBtn.addActionListener(e -> {
            String selected = cartList.getSelectedValue();
            if (selected != null) {
                int id = Integer.parseInt(selected.split("\\.")[0].trim());
                cart.removeFromCart(id);
                cartModel.removeElement(selected);
                updateTotal();
                setStatus("Item removed from cart.");
            } else {
                setStatus("Select an item to remove first.");
            }
        });

        clearBtn.addActionListener(e -> {
            cart.clearCart();
            cartModel.clear();
            updateTotal();
            setStatus("Cart cleared.");
        });

        btnPanel.add(removeBtn);
        btnPanel.add(clearBtn);

        JButton checkoutBtn = createButton("✔  Checkout", new Color(30, 39, 97), Color.WHITE);
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        checkoutBtn.setPreferredSize(new Dimension(0, 44));

        checkoutBtn.addActionListener(e -> {
            if (cartModel.isEmpty()) {
                setStatus("Your cart is empty!");
                return;
            }
            double total = cart.calculateTotal();
            checkoutBtn.setText("Processing...");
            checkoutBtn.setEnabled(false);

            new Thread(() -> {
                List<Product> cartItems = new ArrayList<>(Arrays.asList(products));
                boolean saved = db.saveOrder(cartItems, total, userEmail);
                SwingUtilities.invokeLater(() -> {
                    checkoutBtn.setText("✔  Checkout");
                    checkoutBtn.setEnabled(true);
                    JOptionPane.showMessageDialog(frame,
                        "Order placed successfully!\n"
                        + "Total: KSh " + String.format("%.2f", total)
                        + (saved ? "\n✓ Order saved to cloud" : "\n⚠ Could not save to cloud"),
                        "✔ Checkout Complete",
                        JOptionPane.INFORMATION_MESSAGE);
                    cart.clearCart();
                    cartModel.clear();
                    updateTotal();
                    setStatus("Order placed! Thank you, " + userEmail);
                });
            }).start();
        });

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 0));
        bottomPanel.setBackground(new Color(245, 247, 255));
        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(totalPanel, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        JPanel checkoutWrapper = new JPanel(new BorderLayout());
        checkoutWrapper.setBackground(new Color(245, 247, 255));
        checkoutWrapper.add(bottomPanel, BorderLayout.NORTH);
        checkoutWrapper.add(checkoutBtn, BorderLayout.SOUTH);

        rightPanel.add(cartTitle, BorderLayout.NORTH);
        rightPanel.add(cartScroll, BorderLayout.CENTER);
        rightPanel.add(checkoutWrapper, BorderLayout.SOUTH);

        frame.add(leftPanel, BorderLayout.WEST);
        frame.add(rightPanel, BorderLayout.CENTER);
    }

    // ── Product Card ─────────────────────────────────────────
    private JPanel createProductCard(Product p) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 235), 1),
            new EmptyBorder(10, 12, 10, 12)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JLabel nameLabel = new JLabel(p.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(new Color(30, 39, 97));

        JLabel priceLabel = new JLabel("KSh " + String.format("%.2f", p.getPrice()));
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        priceLabel.setForeground(new Color(100, 100, 140));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(Color.WHITE);
        textPanel.add(nameLabel);
        textPanel.add(priceLabel);

        JButton addBtn = createButton("+ Add", new Color(74, 144, 217), Color.WHITE);
        addBtn.setPreferredSize(new Dimension(80, 36));
        addBtn.addActionListener(e -> {
            cart.addToCart(p);
            cartModel.addElement(p.getId() + ". " + p.getName()
                + "  —  KSh " + String.format("%.2f", p.getPrice()));
            updateTotal();
            setStatus(p.getName() + " added to cart!");
        });

        card.add(textPanel, BorderLayout.CENTER);
        card.add(addBtn, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(245, 247, 255));
                textPanel.setBackground(new Color(245, 247, 255));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                textPanel.setBackground(Color.WHITE);
            }
        });

        return card;
    }

    // ── Helpers ──────────────────────────────────────────────
    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    private void updateTotal() {
        totalLabel.setText("Total: KSh " + String.format("%.2f", cart.calculateTotal()));
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }
}