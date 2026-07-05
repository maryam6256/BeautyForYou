package oopfinalproject;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

abstract class User {
    private String username;
    private String password;
    private String role; 
     User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
    public String getUsername(){
        return username; 
    }
    public String getPassword(){
        return password; 
    }
    public String getRole() {
        return role; 
    }
    public abstract String displayWelcomeMessage();
}

class Admin extends User {
     Admin(String username, String password) {
        super(username, password, "Admin");
    }
    @Override
    public String displayWelcomeMessage() {
        return " Admin Panel";
    }
}

class Customer extends User {
    private ArrayList<Product> cart; 
     Customer(String username, String password) {
        super(username, password, "Customer");
        this.cart = new ArrayList<>();
    }
    @Override
    public String displayWelcomeMessage() {
        return "Customer Panel";
    }
    public ArrayList<Product> getCart(){
        return cart; 
    }
}

class Product {
    private String id;
    private String name;
    private double price;
    private String category;
    public Product(String id, String name, double price, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
    }
    public String getId(){
        return id; 
    }
    public String getName() {
        return name; 
    }
    public double getPrice(){
        return price; 
    }
    public String getCategory(){
        return category; 
    }
}

class Oopfinalproject extends JFrame {
    private ArrayList<Product> catalog = new ArrayList<>();
    private ArrayList<User> userDatabase = new ArrayList<>();
    private ArrayList<String> productReviews = new ArrayList<>();
    private User currentUser = null;
    private final String INVENTORY_FILE = "inventory.txt";
    private final String USERS_FILE = "users.txt";
    private final String REVIEWS_FILE = "reviews.txt";
    private final Color pastelPink   = new Color(255, 224, 230);
    private final Color pastelBlue   = new Color(202, 231, 255);
    private final Color pastelYellow = new Color(255, 253, 208);
    private final Color mintGreen    = new Color(212, 239, 223);
    private final Color deepRose     = new Color(114, 36, 62);
    private final Font bubblyHeading   = new Font("Comic Sans MS", Font.BOLD, 30);
    private final Font handwrittenText = new Font("Segoe Print", Font.ITALIC, 20);
    
    private JDesktopPane desktopPane;
    // Main container pane to cleanly hold background dashboard layouts safely beneath internal frames
    private JPanel baseContentPanel; 

    Oopfinalproject(){
        setTitle("Skincare Boutique Manager");
        setSize(600, 750); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Root container is the desktop pane
        desktopPane = new JDesktopPane();
        desktopPane.setBackground(pastelPink);
        setContentPane(desktopPane);

        // Nested background panel that handles structural switching without trapping components
        baseContentPanel = new JPanel(new BorderLayout());
        baseContentPanel.setBounds(0, 0, 585, 710); // Standard bounds matching frame display area
        baseContentPanel.setOpaque(false);
        desktopPane.add(baseContentPanel, JDesktopPane.FRAME_CONTENT_LAYER);

        loadAllDataFromFiles();
        showLoginScreen();
    }

    private void showInternalAlertFrame(String title, String message, Color bgColor) {
        JInternalFrame iframe = new JInternalFrame(title, true, true, false, false);
        iframe.setSize(350, 180);
        iframe.setLocation((desktopPane.getWidth() - 350) / 2, (desktopPane.getHeight() - 180) / 2);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(bgColor);
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JTextArea msgArea = new JTextArea(message);
        msgArea.setFont(new Font("Arial", Font.PLAIN, 14));
        msgArea.setWrapStyleWord(true);
        msgArea.setLineWrap(true);
        msgArea.setEditable(false);
        msgArea.setBackground(bgColor);
        msgArea.setForeground(deepRose);
        msgArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton btnClose = createStyledButton("Dismiss", pastelPink);
        btnClose.setMaximumSize(new Dimension(120, 30));
        btnClose.setFont(new Font("Arial", Font.BOLD, 12));
        btnClose.addActionListener(e -> iframe.dispose());
        
        contentPanel.add(msgArea);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(btnClose);
        
        iframe.add(contentPanel);
        desktopPane.add(iframe, JDesktopPane.MODAL_LAYER); // Explicitly display on pop-up layer
        iframe.setVisible(true);
        try { iframe.setSelected(true); } catch (Exception e) {}
    }
    
    private void showMainDashboard() {
        baseContentPanel.removeAll();

        JPanel dashboardPanel = new JPanel();
        dashboardPanel.setLayout(new BoxLayout(dashboardPanel, BoxLayout.Y_AXIS));
        dashboardPanel.setBackground(pastelPink);
        dashboardPanel.setBorder(new EmptyBorder(30, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Skincare Paradise 🌸");
        titleLabel.setFont(bubblyHeading);
        titleLabel.setForeground(deepRose);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel statusLabel = new JLabel(currentUser.displayWelcomeMessage());
        statusLabel.setFont(handwrittenText);
        statusLabel.setForeground(deepRose);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        dashboardPanel.add(titleLabel);
        dashboardPanel.add(statusLabel);
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        if (currentUser instanceof Admin) {
            JButton btnAdd = createStyledButton("Add New Product", pastelBlue);
            JButton btnRemove = createStyledButton("Remove Product from Store", pastelBlue);
            JButton btnStock = createStyledButton("View Total Master Stock", pastelBlue);
            
            btnAdd.addActionListener(e -> openAdminAddProductDialog());
            btnRemove.addActionListener(e -> openAdminRemoveProductDialog());
            btnStock.addActionListener(e -> displayCatalogView(true));
            
            dashboardPanel.add(btnAdd); 
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            dashboardPanel.add(btnRemove); 
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            dashboardPanel.add(btnStock);
        } else {
            Customer cUser = (Customer) currentUser;
            JButton btnShop = createStyledButton("Browse & Add to Cart", pastelBlue);
            JButton btnCart = createStyledButton("View Cart & Checkout (" + cUser.getCart().size() + " items)", mintGreen);
            JButton btnReviews = createStyledButton("Read & Write Reviews", pastelBlue);
            JButton btnQa = createStyledButton("View Interactive Store Q&A", mintGreen);

            btnShop.addActionListener(e -> displayCatalogView(false));
            btnCart.addActionListener(e -> openCustomerCartSystem());
            btnReviews.addActionListener(e -> handleReviewDashboard());                 
            btnQa.addActionListener(e -> displayQaDashboard());
            
            dashboardPanel.add(btnShop); 
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            dashboardPanel.add(btnCart); 
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 40)));
            dashboardPanel.add(btnReviews);
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            dashboardPanel.add(btnQa);
        }

        JButton btnLogout = createStyledButton("Log Out Session", pastelPink);
        btnLogout.addActionListener(e -> {
            currentUser = null;
            showLoginScreen();
        });
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        dashboardPanel.add(btnLogout);

        JPanel outerLayout = new JPanel(new BorderLayout());
        outerLayout.add(dashboardPanel, BorderLayout.CENTER);
        outerLayout.add(createStatusBar("Data Sync Verified File Engine Active."), BorderLayout.SOUTH);

        baseContentPanel.add(outerLayout, BorderLayout.CENTER);
        desktopPane.revalidate();
        desktopPane.repaint();
    }

    private void showLoginScreen() {
        baseContentPanel.removeAll();
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(pastelPink);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));
        
        JLabel mainTitle = new JLabel("Beauty Oasis");
        mainTitle.setFont(bubblyHeading);
        mainTitle.setForeground(deepRose);
        mainTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextField txtUser = new JTextField(20);
        JPasswordField txtPass = new JPasswordField(20);
        txtUser.setFont(new Font("Arial", Font.PLAIN, 20));
        txtPass.setFont(new Font("Arial", Font.PLAIN, 20));
        txtUser.setPreferredSize(new Dimension(250, 30));
        txtUser.setMaximumSize(new Dimension(250, 30)); 
        txtPass.setPreferredSize(new Dimension(250, 30));
        txtPass.setMaximumSize(new Dimension(250, 30));
        
        JButton btnLogin = createStyledButton("Login Account", pastelBlue);
        JButton btnSignUp = createStyledButton("Sign-Up as Customer", pastelYellow);
        
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                String username = txtUser.getText().trim();
                String password = new String(txtPass.getPassword()).trim();
                for (User u : userDatabase) {
                    if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(password)) {
                        currentUser = u;
                        showMainDashboard();
                        return;
                    }
                }
                showInternalAlertFrame("Auth Error", "Invalid username or password entry.", pastelYellow);
            }
        });

        btnSignUp.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                String username = txtUser.getText().trim();
                String password = new String(txtPass.getPassword()).trim();
                if (username.isEmpty() || password.isEmpty()) {
                    showInternalAlertFrame("Form Empty", "Fields cannot be blank!", pastelYellow);
                    return;
                }          
                userDatabase.add(new Customer(username, password));
                saveUsersToFile(); 
                showInternalAlertFrame("Sign-Up Complete", "Profile Registered Successfully!", mintGreen);
            }
        });

        panel.add(mainTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        panel.add(createFormLabel("Username:"));
        panel.add(txtUser);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(createFormLabel("Password:"));
        panel.add(txtPass);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        panel.add(btnLogin);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(btnSignUp);
        
        baseContentPanel.add(panel, BorderLayout.CENTER);
        desktopPane.revalidate();
        desktopPane.repaint();
    }

    

    private void openAdminAddProductDialog() {
        JInternalFrame formFrame = new JInternalFrame("Add New Magic Product", false, true, false, false);
        formFrame.setSize(400, 280);
        formFrame.setLocation((desktopPane.getWidth() - 400) / 2, (desktopPane.getHeight() - 280) / 2);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        formPanel.setBackground(pastelYellow);
        formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField catField = new JTextField();

        formPanel.add(createFormLabel("Product ID:")); formPanel.add(idField);
        formPanel.add(createFormLabel("Product Name:")); formPanel.add(nameField);
        formPanel.add(createFormLabel("Price (Rs.):")); formPanel.add(priceField);
        formPanel.add(createFormLabel("Category:")); formPanel.add(catField);

        JButton btnSave = createStyledButton("Save Product", mintGreen);
        JButton btnCancel = createStyledButton("Cancel", pastelPink);

        btnSave.addActionListener(e -> {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String cat = catField.getText().trim();
                
                if(id.isEmpty() || name.isEmpty() || cat.isEmpty()) {
                    throw new Exception("Input fields cannot be left empty.");
                }
                double price = Double.parseDouble(priceField.getText().trim());

                catalog.add(new Product(id, name, price, cat));
                saveInventoryToFile();
                formFrame.dispose();
                showInternalAlertFrame("Success", "Product added to the catalog and saved to file!", mintGreen);
                showMainDashboard();
            } catch (NumberFormatException ex) {
                formFrame.dispose();
                showInternalAlertFrame("NumberFormatException Alert", "Oops! Price values must contain numerical digits only.", pastelYellow);
            } catch (Exception ex) {
                formFrame.dispose();
                showInternalAlertFrame("Validation Error", ex.getMessage(), pastelYellow);
            }
        });

        btnCancel.addActionListener(e -> formFrame.dispose());
        formPanel.add(btnSave); formPanel.add(btnCancel);

        formFrame.add(formPanel);
        desktopPane.add(formFrame, JDesktopPane.MODAL_LAYER);
        formFrame.setVisible(true);
    }

    private void openAdminRemoveProductDialog() {
        if(catalog.isEmpty()){
            showInternalAlertFrame("Inventory Alert", "No items available to remove!", pastelYellow);
            return;
        }
        
        JInternalFrame removeFrame = new JInternalFrame("Remove Inventory Node", false, true, false, false);
        removeFrame.setSize(400, 300);
        removeFrame.setLocation((desktopPane.getWidth() - 400) / 2, (desktopPane.getHeight() - 300) / 2);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(pastelYellow);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        StringBuilder sb = new StringBuilder("Select item index to remove:\n\n");
        for(int i=0; i<catalog.size(); i++) {
            sb.append("[").append(i+1).append("] ").append(catalog.get(i).getName()).append("\n");
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setBackground(pastelYellow);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(360, 150));

        JTextField inputField = new JTextField();
        inputField.setMaximumSize(new Dimension(360, 30));

        JButton btnConfirm = createStyledButton("Remove Item", pastelPink);
        btnConfirm.addActionListener(e -> {
            String input = inputField.getText().trim();
            if(!input.isEmpty()) {
                try {
                    int indexToRemove = Integer.parseInt(input) - 1;
                    if(indexToRemove >= 0 && indexToRemove < catalog.size()) {
                        Product removed = catalog.remove(indexToRemove);
                        saveInventoryToFile(); 
                        removeFrame.dispose();
                        showInternalAlertFrame("Done", removed.getName() + " removed successfully!", mintGreen);
                        showMainDashboard();
                    } else {
                        showInternalAlertFrame("Error", "Index mismatch value range.", pastelYellow);
                    }
                } catch (Exception ex) {
                    showInternalAlertFrame("Error", "Invalid digit index signature chosen.", pastelYellow);
                }
            }
        });

        panel.add(scroll);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(createFormLabel("Enter Index Number:"));
        panel.add(inputField);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnConfirm);

        removeFrame.add(panel);
        desktopPane.add(removeFrame, JDesktopPane.MODAL_LAYER);
        removeFrame.setVisible(true);
    }

    private void displayCatalogView(boolean isAdminMode) {
        JInternalFrame catalogFrame = new JInternalFrame(isAdminMode ? "Master Stock Inventory" : "Marketplace Catalog", false, true, false, false);
        catalogFrame.setSize(450, 420);
        catalogFrame.setLocation((desktopPane.getWidth() - 450) / 2, (desktopPane.getHeight() - 420) / 2);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(mintGreen);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        StringBuilder sb = new StringBuilder();
        sb.append("Store Marketplace Catalog Sheets\n");
        sb.append("==============================================\n\n");
        for (int i = 0; i < catalog.size(); i++) {
            Product p = catalog.get(i);
            sb.append(String.format("[%d]  %s (ID: %s)\n", (i + 1), p.getName(), p.getId()));
            sb.append(String.format("    Category: %s  ·  Price: Rs. %.2f\n", p.getCategory(), p.getPrice()));
            sb.append("-----------------------------------------------------\n");
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(handwrittenText.deriveFont(14.0f));
        textArea.setBackground(mintGreen);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(410, 250));

        panel.add(scrollPane);

        if (!isAdminMode) {
            JTextField inputField = new JTextField();
            inputField.setMaximumSize(new Dimension(410, 30));
            JButton btnAdd = createStyledButton("Add Selection to Cart", pastelBlue);
            
            btnAdd.addActionListener(e -> {
                String selection = inputField.getText().trim();
                if (!selection.isEmpty()) {
                    try {
                        int targetIndex = Integer.parseInt(selection) - 1; 
                        if (targetIndex >= 0 && targetIndex < catalog.size()) {
                            Customer c = (Customer) currentUser;
                            c.getCart().add(catalog.get(targetIndex)); 
                            catalogFrame.dispose();
                            showInternalAlertFrame("Cart Updated", "Product loaded into dynamic cart container.", mintGreen);
                            showMainDashboard();
                        } else {
                            showInternalAlertFrame("Selection Error", "Item selection out of bounds range.", pastelYellow);
                        }
                    } catch (NumberFormatException ex) {
                        showInternalAlertFrame("Typo Alert", "Please enter simple sequential numbers only.", pastelYellow);
                    }
                }
            });
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            panel.add(createFormLabel("Type item number [#] to buy:"));
            panel.add(inputField);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            panel.add(btnAdd);
        } else {
            JButton btnClose = createStyledButton("Close View", pastelPink);
            btnClose.addActionListener(e -> catalogFrame.dispose());
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            panel.add(btnClose);
        }

        catalogFrame.add(panel);
        desktopPane.add(catalogFrame, JDesktopPane.MODAL_LAYER);
        catalogFrame.setVisible(true);
    }

    private void openCustomerCartSystem() {
        Customer client = (Customer) currentUser;
        ArrayList<Product> basket = client.getCart();

        if (basket.isEmpty()) {
            showInternalAlertFrame("Cart Empty", "Your cart is completely empty!", pastelBlue);
            return;
        }

        JInternalFrame cartFrame = new JInternalFrame("Invoice Hub 🛒", false, true, false, false);
        cartFrame.setSize(450, 400);
        cartFrame.setLocation((desktopPane.getWidth() - 450) / 2, (desktopPane.getHeight() - 400) / 2);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(mintGreen);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        StringBuilder sb = new StringBuilder("Live Shopping Cart parameters \n\n");
        double grandTotal = 0;
        for (int i = 0; i < basket.size(); i++) {
            sb.append(String.format("[%d] %s - Rs. %.2f\n", (i + 1), basket.get(i).getName(), basket.get(i).getPrice()));
            grandTotal += basket.get(i).getPrice();
        }
        sb.append("\n=================================");
        sb.append("\nGrand Total Checkout Valuation: Rs. ").append(grandTotal);

        JTextArea area = new JTextArea(sb.toString());
        area.setBackground(mintGreen);
        area.setFont(handwrittenText.deriveFont(14.0f));
        area.setEditable(false);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(410, 180));
        panel.add(scroll);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        btnPanel.setBackground(mintGreen);
        JButton btnPay = createStyledButton("Checkout", pastelBlue);
        JButton btnDrop = createStyledButton("Remove Item", pastelPink);

        btnPay.addActionListener(e -> {
            cartFrame.dispose();
            openCheckoutFieldsFrame(basket);
        });

        btnDrop.addActionListener(e -> {
            cartFrame.dispose();
            JInternalFrame dropFrame = new JInternalFrame("Drop Item", false, true, false, false);
            dropFrame.setSize(350, 150);
            dropFrame.setLocation((desktopPane.getWidth() - 350) / 2, (desktopPane.getHeight() - 150) / 2);
            JPanel dPanel = new JPanel(new FlowLayout());
            dPanel.setBackground(pastelPink);
            JTextField dropField = new JTextField(10);
            JButton btnConfirmDrop = createStyledButton("Drop", deepRose);
            btnConfirmDrop.setForeground(Color.WHITE);
            
            btnConfirmDrop.addActionListener(ev -> {
                try {
                    int dropIdx = Integer.parseInt(dropField.getText().trim()) - 1;
                    if (dropIdx >= 0 && dropIdx < basket.size()) {
                        basket.remove(dropIdx);
                        dropFrame.dispose();
                        showInternalAlertFrame("Item Removed", "Item popped away from cart.", mintGreen);
                        showMainDashboard();
                    }
                } catch(Exception ex) {
                    dropFrame.dispose();
                    showInternalAlertFrame("Error", "Invalid index value.", pastelYellow);
                }
            });
            dPanel.add(createFormLabel("Item # to drop:"));
            dPanel.add(dropField);
            dPanel.add(btnConfirmDrop);
            dropFrame.add(dPanel);
            desktopPane.add(dropFrame, JDesktopPane.MODAL_LAYER);
            dropFrame.setVisible(true);
        });

        btnPanel.add(btnPay); btnPanel.add(btnDrop);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnPanel);

        cartFrame.add(panel);
        desktopPane.add(cartFrame, JDesktopPane.MODAL_LAYER);
        cartFrame.setVisible(true);
    }

    private void openCheckoutFieldsFrame(ArrayList<Product> basket) {
        JInternalFrame checkoutFrame = new JInternalFrame("Shipping Descriptors", false, true, false, false);
        checkoutFrame.setSize(400, 200);
        checkoutFrame.setLocation((desktopPane.getWidth() - 400) / 2, (desktopPane.getHeight() - 200) / 2);

        JPanel detailPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        detailPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JTextField txtPhone = new JTextField();
        JTextField txtAddr = new JTextField();

        detailPanel.add(new JLabel("Phone Number:")); detailPanel.add(txtPhone);
        detailPanel.add(new JLabel("Home Address:")); detailPanel.add(txtAddr);

        JButton btnComplete = createStyledButton("Verify Order", mintGreen);
        btnComplete.addActionListener(e -> {
            if (!txtPhone.getText().trim().isEmpty() && !txtAddr.getText().trim().isEmpty()) {
                checkoutFrame.dispose();
                showInternalAlertFrame("Order Processed", "Order Verified successfully!\nReceipt packet generated.", mintGreen);
                basket.clear(); 
                showMainDashboard();
            } else {
                checkoutFrame.dispose();
                showInternalAlertFrame("Checkout Incomplete", "Checkout halted due to missing parameters.", pastelYellow);
            }
        });

        detailPanel.add(btnComplete);
        checkoutFrame.add(detailPanel);
        desktopPane.add(checkoutFrame, JDesktopPane.MODAL_LAYER);
        checkoutFrame.setVisible(true);
    }

   private void handleReviewDashboard() {
        JInternalFrame reviewFrame = new JInternalFrame("Client Testimonials Terminal", false, true, false, false);
        reviewFrame.setSize(450, 420);
        reviewFrame.setLocation((desktopPane.getWidth() - 450) / 2, (desktopPane.getHeight() - 420) / 2);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(mintGreen);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        StringBuilder sb = new StringBuilder("Public Community Feedback Arrays 💬\n\n");
        for (String line : productReviews) {
            sb.append("- ").append(line).append("\n\n");
        }
        
        JTextArea area = new JTextArea(sb.toString());
        area.setFont(handwrittenText.deriveFont(14.0f));
        area.setBackground(mintGreen);
        area.setEditable(false); 
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(410, 220));
        panel.add(scroll);

        JTextField inputReview = new JTextField();
        inputReview.setMaximumSize(new Dimension(410, 30));
        
        JButton btnWrite = createStyledButton("Write a Review", pastelBlue);
        btnWrite.addActionListener(e -> {
            String text = inputReview.getText().trim();
            if (!text.isEmpty()) {
                productReviews.add(text + " [Shared by: " + currentUser.getUsername() + "]");
                saveReviewsToFile(); 
                reviewFrame.dispose();
                handleReviewDashboard(); 
            }
        });

        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(createFormLabel("Compose review line:"));
        panel.add(inputReview);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnWrite);

        reviewFrame.add(panel);
        desktopPane.add(reviewFrame, JDesktopPane.MODAL_LAYER);
        reviewFrame.setVisible(true);
    }

    private void displayQaDashboard() {
        JInternalFrame qaFrame = new JInternalFrame("Information Desk & FAQ Matrix", false, true, false, false);
        qaFrame.setSize(480, 350);
        qaFrame.setLocation((desktopPane.getWidth() - 480) / 2, (desktopPane.getHeight() - 350) / 2);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(pastelYellow);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String PageHeader = "Frequently Asked System Q&A Desk \n\n"; 
        String QA = " Q: How can I choose products matching my skin type?\n" +
                     " Q: Where are your core local branch operations located?\n\n"+
                     " A: All catalog items track mild formulas safe for normal context states.\n"+
                     " A: 1. Sector H-8 Plaza Center Arcade, Islamabad, Pakistan.\n"+
                     "    2. Centaurus Commercial Mall Complex Wing, Islamabad.\n";

        JTextArea area = new JTextArea(PageHeader + QA); 
        area.setFont(new Font("Monospaced", Font.BOLD, 13));
        area.setBackground(pastelYellow);
        area.setEditable(false);
        
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(440, 240));
        panel.add(scroll);

        JButton btnClose = createStyledButton("Close Desk", pastelPink);
        btnClose.addActionListener(e -> qaFrame.dispose());
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnClose);

        qaFrame.add(panel);
        desktopPane.add(qaFrame, JDesktopPane.MODAL_LAYER);
        qaFrame.setVisible(true);
    }

    private void saveInventoryToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(INVENTORY_FILE))) {
            for (Product p : catalog) {
                bw.write(p.getId() + "," + p.getName() + "," + p.getPrice() + "," + p.getCategory());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("File output stream write error: " + e.getMessage());
        }
    }
    private void saveUsersToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (User u : userDatabase) {
                bw.write(u.getUsername() + "," + u.getPassword() + "," + u.getRole());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("User database storage stream failed.");
        }
    }

    private void saveReviewsToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(REVIEWS_FILE))) {
            for (String review : productReviews) {
                bw.write(review);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Review file compilation pipeline interrupted.");
        }
    }

    private void loadAllDataFromFiles() {
        File invFile = new File(INVENTORY_FILE);
        if (invFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(invFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length == 4) {
                        catalog.add(new Product(data[0], data[1], Double.parseDouble(data[2]), data[3]));
                    }
                }
            } catch (Exception e) { System.out.println("Inventory loader mismatch parsing exception."); }
        } else {
            catalog.add(new Product("P01", "Glow Serum 30ml", 2400.0, "Serums"));
            catalog.add(new Product("P02", "Rose Water Toner", 850.0, "Toners"));
            catalog.add(new Product("P03", "SPF 50 Sunscreen", 1600.0, "Suncare"));
            saveInventoryToFile();
        }

        File uFile = new File(USERS_FILE);
        if (uFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(uFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length == 3) {
                        if (data[2].equals("Admin")) {
                            userDatabase.add(new Admin(data[0], data[1]));
                        } else {
                            userDatabase.add(new Customer(data[0], data[1]));
                        }
                    }
                }
            } catch (Exception e) { System.out.println("User profile structure reading error mapping."); }
        } else {
            userDatabase.add(new Admin("admin", "123"));
            userDatabase.add(new Customer("user", "123"));
            saveUsersToFile();
        }
        File revFile = new File(REVIEWS_FILE);
        if (revFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(revFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    productReviews.add(line);
                }
            } catch (Exception e) { System.out.println("Review collection line extraction fail context."); }
        } else {
            productReviews.add("Glow Serum: Cleared my spots instantly! ★★★★★");
            saveReviewsToFile();
        }
    }
    
    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(handwrittenText.deriveFont(14.0f)); 
        btn.setBackground(bg);
        btn.setForeground(deepRose); 
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(340, 40));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        return btn;
    }
    private JLabel createFormLabel(String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(handwrittenText.deriveFont(14.0f)); 
        label.setForeground(deepRose);
        return label;
    }
    private JPanel createStatusBar(String text) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        bar.setBackground(mintGreen);
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        textLabel.setForeground(new Color(40, 90, 60));
        bar.add(textLabel);
        return bar;
    }
    public static void main(String[] args) {
       Oopfinalproject frame = new Oopfinalproject();
       frame.setVisible(true);
    }
}