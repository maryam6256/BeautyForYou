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
public class Oopfinalproject extends JFrame{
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
     Oopfinalproject(){
        setTitle("Skincare Boutique Manager");
        setSize(550, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        loadAllDataFromFiles();
        showLoginScreen();
    }
    private void showLoginScreen() {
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
            
            JOptionPane.showMessageDialog(Oopfinalproject.this, "Invalid username or password entry.", 
                    "Auth Error", JOptionPane.ERROR_MESSAGE);
                    }
        });
        btnSignUp.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword()).trim();
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(Oopfinalproject.this, "Fields cannot be blank!", 
                        "Form Empty", JOptionPane.WARNING_MESSAGE);
                return;
            }          
            userDatabase.add(new Customer(username, password));
            saveUsersToFile(); 
            JOptionPane.showMessageDialog(Oopfinalproject.this, "Profile Registered Successfully!", 
                    "Sign-Up Complete", JOptionPane.INFORMATION_MESSAGE);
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
        setContentPane(panel);
        revalidate();
        repaint();
    }
    private void showMainDashboard() {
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
            btnAdd.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    openAdminAddProductDialog();
                }
            });
            btnRemove.addActionListener( new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                openAdminRemoveProductDialog();
            }
        });
            btnStock.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    displayCatalogView(true);
                }
            });
            dashboardPanel.add(btnAdd); 
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            dashboardPanel.add(btnRemove); 
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            dashboardPanel.add(btnStock);
        } else {
            Customer cUser = (Customer) currentUser;
            JButton btnShop = createStyledButton("Browse & Add to Cart", pastelBlue);
            JButton btnCart = createStyledButton("View Cart & Checkout (" + 
                    cUser.getCart().size() + " items)", mintGreen);
            JButton btnReviews = createStyledButton("Read & Write Reviews", pastelBlue);
            JButton btnQa = createStyledButton("View Interactive Store Q&A", mintGreen);

            btnShop.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    displayCatalogView(false);
                }
            });
            btnCart.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    openCustomerCartSystem();
                }
            });
            btnReviews.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                     handleReviewDashboard();
                }
            });                 
            btnQa.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    displayQaDashboard();
                }
            });
            dashboardPanel.add(btnShop); 
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            dashboardPanel.add(btnCart); 
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 40)));
            dashboardPanel.add(btnReviews);
            dashboardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            dashboardPanel.add(btnQa);
        }

        JButton btnLogout = createStyledButton("Log Out Session", pastelPink);
        btnLogout.addActionListener(new ActionListener() {
            @Override
                    public void actionPerformed(ActionEvent e){
                        currentUser = null;
                        showLoginScreen();
                    }           
        });
        dashboardPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        dashboardPanel.add(btnLogout);

        JPanel outerLayout = new JPanel(new BorderLayout());
        outerLayout.add(dashboardPanel, BorderLayout.CENTER);
        outerLayout.add(createStatusBar("Data Sync Verified File Engine Active."), BorderLayout.SOUTH);

        setContentPane(outerLayout);
        revalidate();
        repaint();
    }
    private void openAdminAddProductDialog() {
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        formPanel.setBackground(pastelYellow);

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField catField = new JTextField();

        formPanel.add(createFormLabel("Product ID:"));
        formPanel.add(idField);
        formPanel.add(createFormLabel("Product Name:"));
        formPanel.add(nameField);
        formPanel.add(createFormLabel("Price (Rs.):"));
        formPanel.add(priceField);
        formPanel.add(createFormLabel("Category:")); 
        formPanel.add(catField);

        int option = JOptionPane.showConfirmDialog(this, formPanel, "Add New Magic Product", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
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
                JOptionPane.showMessageDialog(this, "Product added to the catalog and saved to file!");
                showMainDashboard();
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Oops! Price values must contain numerical digits only.",
                        "NumberFormatException Alert", JOptionPane.ERROR_MESSAGE);
                openAdminAddProductDialog();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
                openAdminAddProductDialog();
            }
        }
    }

    private void openAdminRemoveProductDialog() {
        if(catalog.isEmpty()){
            JOptionPane.showMessageDialog(this, "No items available to remove!");
            return;
        }
        
        StringBuilder sb = new StringBuilder("Select item index to remove:\n\n");
        for(int i=0; i<catalog.size(); i++) {
            sb.append("[").append(i+1).append("] ").append(catalog.get(i).getName()).append("\n");
        }
        
        String input = JOptionPane.showInputDialog(this, sb.toString(), "Remove Inventory Node", JOptionPane.WARNING_MESSAGE);
        if(input != null && !input.trim().isEmpty()) {
            try {
                int indexToRemove = Integer.parseInt(input.trim()) - 1;
                if(indexToRemove >= 0 && indexToRemove < catalog.size()) {
                    Product removed = catalog.remove(indexToRemove);
                    saveInventoryToFile(); 
                    JOptionPane.showMessageDialog(this, removed.getName() + " removed successfully!");
                    showMainDashboard();
                } else {
                    JOptionPane.showMessageDialog(this, "Index mismatch value range.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid digit index signature chosen.");
            }
        }
    }
    private void displayCatalogView(boolean isAdminMode) {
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
        textArea.setFont(handwrittenText);
        textArea.setBackground(mintGreen);
        textArea.setEditable(false);

       
Font largerHandwritten = handwrittenText.deriveFont(16.0f); 
textArea.setFont(largerHandwritten);
textArea.setBackground(mintGreen);
textArea.setEditable(false);

textArea.setLineWrap(true);
textArea.setWrapStyleWord(true);

JScrollPane scrollPane = new JScrollPane(textArea);
scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

scrollPane.setPreferredSize(new java.awt.Dimension(650, 350)); 
if (isAdminMode) {
    JOptionPane.showMessageDialog(this, scrollPane, "Master Stock Inventory", JOptionPane.PLAIN_MESSAGE);
} else {
    String selection = JOptionPane.showInputDialog(this, scrollPane, "Type the item number [#] to add to your Cart:", JOptionPane.QUESTION_MESSAGE);
    
    if (selection != null && !selection.trim().isEmpty()) {
        try {
            int targetIndex = Integer.parseInt(selection.trim()) - 1; 
            if (targetIndex >= 0 && targetIndex < catalog.size()) {
                Customer c = (Customer) currentUser;
                c.getCart().add(catalog.get(targetIndex)); 
                JOptionPane.showMessageDialog(this, "Product loaded into dynamic cart container.");
                showMainDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Item selection out of bounds range.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter simple sequential numbers only.", "Typo Alert", JOptionPane.ERROR_MESSAGE);
        }
    }
}
}

    private void openCustomerCartSystem() {
        Customer client = (Customer) currentUser;
        ArrayList<Product> basket = client.getCart();

        if (basket.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is completely empty!", "Cart Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Live Shopping Cart parameters 🛒\n\n");
        double grandTotal = 0;
        for (int i = 0; i < basket.size(); i++) {
            sb.append(String.format("[%d] %s - Rs. %.2f\n", (i + 1), basket.get(i).getName(), basket.get(i).getPrice()));
            grandTotal += basket.get(i).getPrice();
        }
        sb.append("\n=================================");
        sb.append("\nGrand Total Checkout Valuation: Rs. ").append(grandTotal);

        JTextArea area = new JTextArea(sb.toString());
        area.setBackground(mintGreen);
        Font largerHandwritten = handwrittenText.deriveFont(16.0f);
        area.setFont(largerHandwritten);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(400, 250));
        

        String[] menuOptions = {"Checkout & Pay", "Remove Item Index", "Back"};
        int decision = JOptionPane.showOptionDialog(this, scroll, "Invoice Hub", 
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, menuOptions, menuOptions[0]);

        if (decision == 0) { 
            JTextField txtPhone = new JTextField();
            JTextField txtAddr = new JTextField();
            JPanel detailPanel = new JPanel(new GridLayout(2, 2, 5, 5));
            detailPanel.add(new JLabel("Phone Number:")); detailPanel.add(txtPhone);
            detailPanel.add(new JLabel("Home Address:")); detailPanel.add(txtAddr);

            int processCheck = JOptionPane.showConfirmDialog(this, detailPanel, "Enter Shipping Descriptors", JOptionPane.OK_CANCEL_OPTION);
            if (processCheck == JOptionPane.OK_OPTION && !txtPhone.getText().trim().isEmpty() && !txtAddr.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, " Order Verified successfully!\nConfirmation receipt packet generated successfully.");
                basket.clear(); 
                showMainDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Checkout halted due to missing parameters.", "Checkout Incomplete", JOptionPane.WARNING_MESSAGE);
            }
        } else if (decision == 1) { 
            String dropIndex = JOptionPane.showInputDialog(this, "Enter the item number [#] to drop:");
            if (dropIndex != null && !dropIndex.trim().isEmpty()) {
                try {
                    int dropIdx = Integer.parseInt(dropIndex.trim()) - 1;
                    if (dropIdx >= 0 && dropIdx < basket.size()) {
                        basket.remove(dropIdx);
                        JOptionPane.showMessageDialog(this, "Item popped away from baseline composition cart list.");
                        openCustomerCartSystem(); 
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Index signatures targeting error.", "Invalid Index", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

   private void handleReviewDashboard() {
    StringBuilder sb = new StringBuilder("Public Community Feedback Arrays 💬\n\n");
    for (String line : productReviews) {
        sb.append("- ").append(line).append("\n\n");
    }
    
    JTextArea area = new JTextArea(sb.toString());
    Font largerHandwritten = handwrittenText.deriveFont(16.0f);
    area.setFont(largerHandwritten);
    area.setBackground(mintGreen);
    area.setEditable(false); 
    area.setLineWrap(true);
    area.setWrapStyleWord(true);

    JScrollPane scroll = new JScrollPane(area);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    scroll.setPreferredSize(new Dimension(650, 350)); 

    String[] reviewOptions = {"Write a Review", "Close Panel"};
    int feedbackPrompt = JOptionPane.showOptionDialog(this, scroll, "Client Testimonials Terminal", 
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, reviewOptions, reviewOptions[0]);

    if (feedbackPrompt == 0) { 
        String text = JOptionPane.showInputDialog(this, "Compose your objective review rating text strings:");
        if (text != null && !text.trim().isEmpty()) {
            productReviews.add(text + " [Shared by: " + currentUser.getUsername() + "]");
            saveReviewsToFile(); 
            handleReviewDashboard(); 
        }
    }
}

    private void displayQaDashboard() {
        String PageHeader = "Frequently Asked System Q&A Desk \n\n"; 
        JTextArea area = new JTextArea(PageHeader); 
        area.setAlignmentX(Component.CENTER_ALIGNMENT);
        area.setAlignmentY(Component.CENTER_ALIGNMENT);
        area.setFont(new Font("Monospaced", Font.BOLD, 20));
        area.setBackground(pastelYellow);
        area.setEditable(false);
        
         String QA = " Q: How can I choose products matching my skin type?\n" +
                     " Q: Where are your core local branch operations located?\n\n"+
                     " A: All catalog items track mild formulas safe for normal context states.\n"+
                     " A: 1. Sector H-8 Plaza Center Arcade, Islamabad, Pakistan.\n"+
                     "    2. Centaurus Commercial Mall Complex Wing, Islamabad.\n";
        JTextArea area1 = new JTextArea(QA);
        area1.setFont(new Font("Monospaced", Font.BOLD, 20));
        area1.setBackground(pastelYellow);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Information Desk & FAQ Matrix", JOptionPane.INFORMATION_MESSAGE);
        JOptionPane.showMessageDialog(this, new JScrollPane(area1), "Information Desk & FAQ Matrix", JOptionPane.INFORMATION_MESSAGE);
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
        btn.setFont(handwrittenText); 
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
        label.setFont(handwrittenText); 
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