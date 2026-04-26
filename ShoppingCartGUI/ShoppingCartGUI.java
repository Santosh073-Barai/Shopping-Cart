import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ShoppingCartGUI {

    static final String DB_URL = "jdbc:sqlite:shopping_cart.db";

    private JFrame frame;
    private JTable table;
    private DefaultTableModel model;
    private JLabel totalLabel;
    private ButtonGroup paymentGroup;
    private JPanel shopPanel;

    public ShoppingCartGUI() {
               
                try {
                    Class.forName("org.sqlite.JDBC");
                } catch (ClassNotFoundException e) {
                    JOptionPane.showMessageDialog(null, "SQLite JDBC driver not found. Please ensure lib/sqlite-jdbc-*.jar is present.", "Driver Error", JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        frame = new JFrame("ABCD Electronics Gadgets");
        frame.setSize(850, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("ABCD Electronics Gadgets", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 30));
        header.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        frame.add(header, BorderLayout.NORTH);

        // Table styling
        model = new DefaultTableModel(new String[]{"ID", "Item", "Price", "Qty"}, 0);
        table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.setShowVerticalLines(false);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        scrollPane.getViewport().setBackground(Color.WHITE);

        // Buttons
        JButton addBtn = createButton("Add Item", new Color(41, 128, 185));
        JButton updateBtn = createButton("Update Quantity", new Color(243, 156, 18));
        JButton removeBtn = createButton("Remove Item", new Color(231, 76, 60));
        JButton checkoutBtn = createButton("Checkout", new Color(39, 174, 96));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(removeBtn);
        btnPanel.add(checkoutBtn);

        totalLabel = new JLabel("Total: $0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        totalLabel.setForeground(new Color(44, 62, 80));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 25, 20));
        bottomPanel.add(btnPanel, BorderLayout.WEST);
        bottomPanel.add(totalLabel, BorderLayout.EAST);

        // Payment Panel
        JPanel paymentPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        paymentPanel.setBackground(Color.WHITE);
        paymentPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), "Select Payment Method", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), new Color(44, 62, 80)));
        
        paymentGroup = new ButtonGroup();
        JRadioButton gpayRadio = new JRadioButton("<html><b>GPay</b></html>", true);
        gpayRadio.setActionCommand("GPay");
        JRadioButton paytmRadio = new JRadioButton("<html><b><span style='color:#002E6E;'>Paytm</span></b></html>");
        paytmRadio.setActionCommand("Paytm");
        JRadioButton phonepeRadio = new JRadioButton("<html><b><span style='color:#5f259f;'>PhonePe</span></b></html>");
        phonepeRadio.setActionCommand("PhonePe");
        JRadioButton visaRadio = new JRadioButton("<html><b>Visa/Card</b> <span style='background:#1A1F71;color:white;font-size:10px;'>&nbsp;VISA&nbsp;</span></html>");
        visaRadio.setActionCommand("Visa/Card");
        
        JRadioButton[] radios = {gpayRadio, paytmRadio, phonepeRadio, visaRadio};
        for(JRadioButton rb : radios) {
            rb.setBackground(Color.WHITE);
            rb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            rb.setFocusPainted(false);
            rb.setCursor(new Cursor(Cursor.HAND_CURSOR));
            paymentGroup.add(rb);
            paymentPanel.add(rb);
        }

        JPanel pwr = new JPanel(new BorderLayout());
        pwr.setBackground(Color.WHITE);
        pwr.setBorder(BorderFactory.createEmptyBorder(10, 20, 5, 20));
        pwr.add(paymentPanel, BorderLayout.CENTER);

        JPanel southContainer = new JPanel();
        southContainer.setLayout(new BoxLayout(southContainer, BoxLayout.Y_AXIS));
        southContainer.setBackground(Color.WHITE);
        southContainer.add(pwr);
        southContainer.add(bottomPanel);

        JPanel cartPanel = new JPanel(new BorderLayout(10, 10));
        cartPanel.setBackground(Color.WHITE);
        cartPanel.add(scrollPane, BorderLayout.CENTER);
        cartPanel.add(southContainer, BorderLayout.SOUTH);

        // Shop Panel
        shopPanel = new JPanel(new GridLayout(0, 3, 15, 15));
        shopPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        shopPanel.setBackground(Color.WHITE);

        JPanel shopTopPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        shopTopPanel.setBackground(Color.WHITE);
        JButton addProductBtn = createButton("Add Product to Store", new Color(46, 204, 113));
        addProductBtn.addActionListener(e -> addNewProductToShop());
        shopTopPanel.add(addProductBtn);

        JPanel shopContainer = new JPanel(new BorderLayout());
        shopContainer.setBackground(Color.WHITE);
        shopContainer.add(shopTopPanel, BorderLayout.NORTH);
        
        JScrollPane shopScrollPane = new JScrollPane(shopPanel);
        shopScrollPane.setBorder(null);
        shopContainer.add(shopScrollPane, BorderLayout.CENTER);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.addTab("Home / Shop", shopContainer);
        tabbedPane.addTab("Shopping Cart", cartPanel);

        frame.add(tabbedPane, BorderLayout.CENTER);

        // Load data
        loadShop();
        loadCart();

        // Button Actions
        addBtn.addActionListener(e -> addItem());
        updateBtn.addActionListener(e -> updateItem());
        removeBtn.addActionListener(e -> removeItem());
        checkoutBtn.addActionListener(e -> checkout());

        frame.setVisible(true);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        // Fallback for flat styling rendering properly on all OS variants without gradients
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return btn;
    }

    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            try {
                double price = Double.parseDouble(model.getValueAt(i, 2).toString());
                int qty = Integer.parseInt(model.getValueAt(i, 3).toString());
                total += price * qty;
            } catch (Exception e) {}
        }
        if (totalLabel != null) {
            totalLabel.setText(String.format("Total: $%.2f", total));
        }
    }


    private void loadShop() {
        shopPanel.removeAll();
        try (Connection con = connect();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM products")) {

            while (rs.next()) {
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                String imgPath = rs.getString("image_path");

                JPanel card = new JPanel(new BorderLayout());
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
                card.setBackground(Color.WHITE);
                
                JLabel nameLabel = new JLabel(name, SwingConstants.CENTER);
                nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
                nameLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
                
                JLabel priceLabel = new JLabel(String.format("$%.2f", price), SwingConstants.CENTER);
                priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                priceLabel.setForeground(new Color(41, 128, 185));
                priceLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

                JPanel textPanel = new JPanel(new GridLayout(2, 1));
                textPanel.setBackground(Color.WHITE);
                textPanel.add(nameLabel);
                textPanel.add(priceLabel);
                
                ImageIcon icon = new ImageIcon(imgPath);
                Image img = icon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
                JLabel imgLabel = new JLabel(new ImageIcon(img), SwingConstants.CENTER);
                imgLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
                
                JButton addToCartBtn = createButton("Add to Cart", new Color(41, 128, 185));
                addToCartBtn.addActionListener(e -> addPredefinedItem(name, price));
                
                JPanel btnContainer = new JPanel();
                btnContainer.setBackground(Color.WHITE);
                btnContainer.add(addToCartBtn);
                
                card.add(textPanel, BorderLayout.NORTH);
                card.add(imgLabel, BorderLayout.CENTER);
                card.add(btnContainer, BorderLayout.SOUTH);
                
                shopPanel.add(card);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        shopPanel.revalidate();
        shopPanel.repaint();
    }

    private void addNewProductToShop() {
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JButton imageBtn = new JButton("Select Image File...");
        JLabel selectedImageLabel = new JLabel("img/earbuds.png"); // Default fallback
        
        String[] selectedFilePath = new String[]{"img/earbuds.png"};
        
        imageBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedFilePath[0] = chooser.getSelectedFile().getAbsolutePath();
                selectedImageLabel.setText(chooser.getSelectedFile().getName());
            }
        });

        Object[] fields = {
                "Product Name:", nameField,
                "Price ($):", priceField,
                "Image:", imageBtn, selectedImageLabel
        };

        int option = JOptionPane.showConfirmDialog(frame, fields, "Add New Product to Store", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                if (name.isEmpty()) throw new Exception("Product name is required.");
                double price = Double.parseDouble(priceField.getText().trim());

                String srcImage = selectedFilePath[0];
                String destName = new java.io.File(srcImage).getName();
                String destImage = "img/" + destName;
                
                try {
                    java.io.File srcFile = new java.io.File(srcImage);
                    java.io.File destFile = new java.io.File(destImage);
                    if (srcFile.exists() && !srcFile.getCanonicalPath().equals(destFile.getCanonicalPath())) {
                        java.nio.file.Files.copy(
                            srcFile.toPath(),
                            destFile.toPath(),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING
                        );
                    }
                } catch (Exception ex) {}

                try (Connection con = connect()) {
                    String sql = "INSERT INTO products (name, price, image_path) VALUES (?, ?, ?)";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setString(1, name);
                    ps.setDouble(2, price);
                    ps.setString(3, destImage);
                    ps.executeUpdate();
                    loadShop();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, "Failed to add product: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Connection connect() throws SQLException {
        Connection con = DriverManager.getConnection(DB_URL);
        try (Statement stmt = con.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS cart (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "item_name TEXT, " +
                    "price REAL, " +
                    "quantity INTEGER)");
            
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS products (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, " +
                    "price REAL, " +
                    "image_path TEXT)");
                    
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS count FROM products");
            if (rs.next() && rs.getInt("count") == 0) {
                String[][] initialProducts = {
                    {"Wireless Earbuds", "49.99", "img/earbuds.png"},
                    {"Electrical Wires", "15.00", "img/wires.png"},
                    {"Data Cables", "19.99", "img/cables.png"},
                    {"Connectors", "9.99", "img/connectors.png"},
                    {"PC Cooling Fan", "24.99", "img/fan.png"}
                };
                for (String[] prod : initialProducts) {
                    stmt.executeUpdate(String.format("INSERT INTO products (name, price, image_path) VALUES ('%s', %s, '%s')", prod[0], prod[1], prod[2]));
                }
            }
        }
        return con;
    }

    private void loadCart() {
        model.setRowCount(0);
        try (Connection con = connect();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM cart")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        updateTotal();
    }

    private void addPredefinedItem(String itemName, double price) {
        try (Connection con = connect()) {
            String checkSql = "SELECT id, quantity FROM cart WHERE item_name=?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setString(1, itemName);
            ResultSet rs = checkPs.executeQuery();
            
            if (rs.next()) {
                int id = rs.getInt("id");
                int qty = rs.getInt("quantity");
                String updateSql = "UPDATE cart SET quantity=? WHERE id=?";
                PreparedStatement updatePs = con.prepareStatement(updateSql);
                updatePs.setInt(1, qty + 1);
                updatePs.setInt(2, id);
                updatePs.executeUpdate();
            } else {
                String sql = "INSERT INTO cart (item_name, price, quantity) VALUES (?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, itemName);
                ps.setDouble(2, price);
                ps.setInt(3, 1);
                ps.executeUpdate();
            }
            loadCart();
            JOptionPane.showMessageDialog(frame, itemName + " added to cart!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to add item: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addItem() {
        JTextField itemNameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField qtyField = new JTextField("1");

        Object[] fields = {
                "Item Name:", itemNameField,
                "Price ($):", priceField,
                "Quantity:", qtyField
        };

        int option = JOptionPane.showConfirmDialog(frame, fields, "Add Custom Item", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                String itemName = itemNameField.getText().trim();
                if (itemName.isEmpty()) {
                    throw new Exception("Item name cannot be empty.");
                }
                
                double price = Double.parseDouble(priceField.getText().trim());
                int qty = Integer.parseInt(qtyField.getText().trim());

                try (Connection con = connect()) {
                    String sql = "INSERT INTO cart (item_name, price, quantity) VALUES (?, ?, ?)";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setString(1, itemName);
                    ps.setDouble(2, price);
                    ps.setInt(3, qty);
                    ps.executeUpdate();

                    loadCart();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(frame, "Please enter valid numbers for Price and Quantity.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Failed to add item: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Select item first");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String newQty = JOptionPane.showInputDialog("Enter new quantity:");

        try (Connection con = connect()) {
            String sql = "UPDATE cart SET quantity=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(newQty));
            ps.setInt(2, id);
            ps.executeUpdate();

            loadCart();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to update item: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resequenceIds(Connection con) throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id FROM cart ORDER BY id")) {
            int expectedId = 1;
            try (PreparedStatement updatePs = con.prepareStatement("UPDATE cart SET id=? WHERE id=?")) {
                while (rs.next()) {
                    int currentId = rs.getInt("id");
                    if (currentId != expectedId) {
                        updatePs.setInt(1, expectedId);
                        updatePs.setInt(2, currentId);
                        updatePs.executeUpdate();
                    }
                    expectedId++;
                }
            }
        }
        // Update sqlite sequence so next insert continues from the highest ID correctly
        try (Statement resetStmt = con.createStatement()) {
            resetStmt.executeUpdate("UPDATE sqlite_sequence SET seq = (SELECT COALESCE(MAX(id), 0) FROM cart) WHERE name = 'cart'");
        } catch (Exception ignore) {}
    }

    private void removeItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Select item first");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        try (Connection con = connect()) {
            String sql = "DELETE FROM cart WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();

            resequenceIds(con);

            loadCart();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to remove item: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void checkout() {
        if (model.getRowCount() == 0) return;
        updateTotal();
        String method = "Unknown";
        if (paymentGroup != null && paymentGroup.getSelection() != null) {
            method = paymentGroup.getSelection().getActionCommand();
        }
        JOptionPane.showMessageDialog(frame, "Payment Processed successfully via " + method + "!\nAmount: " + totalLabel.getText().replace("Total: ", ""));

        try (Connection con = connect();
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate("DELETE FROM cart");
            resequenceIds(con);
            loadCart();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Checkout failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new ShoppingCartGUI();
    }
}
