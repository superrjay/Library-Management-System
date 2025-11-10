package com.library.system;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicButtonUI;

public class AdminDashboard extends JFrame {
    private static final long serialVersionUID = 1L;
    private User currentUser;
    
    // Custom colors
    private final Color PRIMARY_COLOR = new Color(64, 128, 255);
    private final Color SECONDARY_COLOR = new Color(100, 150, 255);
    private final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color TEXT_COLOR = new Color(51, 51, 51);
    private final Color SUCCESS_COLOR = new Color(46, 160, 67);
    private final Color ERROR_COLOR = new Color(220, 53, 69);
    
    // Components
    private JTabbedPane tabbedPane;
    private JPanel sidebarPanel;
    private JLabel welcomeLabel;
    private JLabel roleLabel;
    private JPanel mainContentPanel;
    
    // Book management components
    private JTable booksTable;
    private DefaultTableModel booksTableModel;
    private JTextField bookTitleField, bookAuthorField, bookIsbnField, bookQuantityField, bookCategoryField;
    private JButton addBookButton, updateBookButton, deleteBookButton, clearBookFormButton;
    
    // User management components
    private JTable usersTable;
    private DefaultTableModel usersTableModel;
    private JTextField userUsernameField, userPasswordField, userNameField, userEmailField;
    private JComboBox<String> userRoleComboBox;
    private JButton addUserButton, updateUserButton, deleteUserButton, clearUserFormButton;
    
    // Reports components
    private JButton bookReportButton, loanReportButton, overdueReportButton;
    
    public AdminDashboard(User user) {
        this.currentUser = user;
        initializeUI();
        setupSidebar();
        setupMainContent();
        loadInitialData();
    }
    
    private void initializeUI() {
        setTitle("Admin Dashboard - Library Management System");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Create main panels
        sidebarPanel = new JPanel();
        sidebarPanel.setPreferredSize(new Dimension(250, getHeight()));
        sidebarPanel.setBackground(new Color(50, 60, 80));
        sidebarPanel.setLayout(new BorderLayout());
        
        mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setBackground(BACKGROUND_COLOR);
        
        add(sidebarPanel, BorderLayout.WEST);
        add(mainContentPanel, BorderLayout.CENTER);
    }
    
    private void setupSidebar() {
        // User info panel
        JPanel userPanel = new JPanel();
        userPanel.setBackground(new Color(40, 50, 70));
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBorder(new EmptyBorder(20, 10, 20, 10));
        
        welcomeLabel = new JLabel("Welcome, " + currentUser.getName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        roleLabel = new JLabel("Administrator");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roleLabel.setForeground(new Color(180, 180, 180));
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        userPanel.add(welcomeLabel);
        userPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        userPanel.add(roleLabel);
        
        // Navigation buttons
        JPanel navPanel = new JPanel();
        navPanel.setBackground(new Color(50, 60, 80));
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        
        String[] navItems = {"Book Management", "User Management", "Reports"};
        for (String item : navItems) {
            JButton navButton = createNavButton(item);
            navButton.addActionListener(e -> switchTab(item));
            navPanel.add(navButton);
            navPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        // Logout button
        JButton logoutButton = createNavButton("Logout");
        logoutButton.addActionListener(e -> {
            new LoginPage().setVisible(true);
            dispose();
        });
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(50, 60, 80));
        bottomPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        bottomPanel.add(logoutButton, BorderLayout.SOUTH);
        
        sidebarPanel.add(userPanel, BorderLayout.NORTH);
        sidebarPanel.add(navPanel, BorderLayout.CENTER);
        sidebarPanel.add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(50, 60, 80));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(250, 40));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(70, 80, 100));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(50, 60, 80));
            }
        });
        
        return button;
    }
    
    private void setupMainContent() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(BACKGROUND_COLOR);
        tabbedPane.setForeground(TEXT_COLOR);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Initialize tabs but don't show tab headers
        tabbedPane.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override protected int calculateTabAreaHeight(int tabPlacement, int horizRunCount, int maxTabHeight) { return 0; }
            @Override protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {}
        });
        
        tabbedPane.addTab("Book Management", createBookManagementTab());
        tabbedPane.addTab("User Management", createUserManagementTab());
        tabbedPane.addTab("Reports", createReportsTab());
        
        mainContentPanel.add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createBookManagementTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("Book Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_COLOR);
        titlePanel.add(titleLabel, BorderLayout.WEST);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Form and table panel
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBackground(BACKGROUND_COLOR);
        
        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(new CompoundBorder(
            new MatteBorder(1, 1, 1, 1, new Color(220, 220, 220)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        formPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Form fields
        bookTitleField = createStyledTextField("Title");
        bookAuthorField = createStyledTextField("Author");
        bookIsbnField = createStyledTextField("ISBN");
        bookQuantityField = createStyledTextField("Quantity");
        bookCategoryField = createStyledTextField("Category");
        
        // Form labels
        addFormField(formPanel, gbc, "Title:", bookTitleField, 0);
        addFormField(formPanel, gbc, "Author:", bookAuthorField, 1);
        addFormField(formPanel, gbc, "ISBN:", bookIsbnField, 2);
        addFormField(formPanel, gbc, "Quantity:", bookQuantityField, 3);
        addFormField(formPanel, gbc, "Category:", bookCategoryField, 4);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(CARD_COLOR);
        
        addBookButton = createStyledButton("Add Book", PRIMARY_COLOR);
        updateBookButton = createStyledButton("Update Book", SECONDARY_COLOR);
        deleteBookButton = createStyledButton("Delete Book", ERROR_COLOR);
        clearBookFormButton = createStyledButton("Clear Form", new Color(120, 120, 120));
        
        buttonPanel.add(addBookButton);
        buttonPanel.add(updateBookButton);
        buttonPanel.add(deleteBookButton);
        buttonPanel.add(clearBookFormButton);
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        
        // Table panel
        String[] bookColumns = {"ID", "Title", "Author", "ISBN", "Quantity", "Category", "Available"};
        booksTableModel = new DefaultTableModel(bookColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        booksTable = new JTable(booksTableModel);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        booksTable.setRowHeight(30);
        booksTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane tableScrollPane = new JScrollPane(booksTable);
        tableScrollPane.setBorder(new CompoundBorder(
            new MatteBorder(1, 1, 1, 1, new Color(220, 220, 220)),
            new EmptyBorder(0, 0, 0, 0)
        ));
        
        // Add panels to content panel
        contentPanel.add(formPanel, BorderLayout.NORTH);
        contentPanel.add(tableScrollPane, BorderLayout.CENTER);
        
        panel.add(contentPanel, BorderLayout.CENTER);
        
        // Add action listeners
        addBookButton.addActionListener(e -> addBook());
        updateBookButton.addActionListener(e -> updateBook());
        deleteBookButton.addActionListener(e -> deleteBook());
        clearBookFormButton.addActionListener(e -> clearBookForm());
        
        booksTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && booksTable.getSelectedRow() != -1) {
                selectBook(booksTable.getSelectedRow());
            }
        });
        
        return panel;
    }
    
    private JPanel createUserManagementTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("User Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_COLOR);
        titlePanel.add(titleLabel, BorderLayout.WEST);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Form and table panel
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBackground(BACKGROUND_COLOR);
        
        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(new CompoundBorder(
            new MatteBorder(1, 1, 1, 1, new Color(220, 220, 220)),
            new EmptyBorder(20, 20, 20, 20)
        ));
        formPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Form fields
        userUsernameField = createStyledTextField("Username");
        userPasswordField = createStyledPasswordField("Password");
        userNameField = createStyledTextField("Full Name");
        userEmailField = createStyledTextField("Email");
        userRoleComboBox = new JComboBox<>(new String[]{"user", "admin"});
        userRoleComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userRoleComboBox.setBackground(Color.WHITE);
        userRoleComboBox.setBorder(new LineBorder(new Color(220, 220, 220), 1));
        
        // Form labels
        addFormField(formPanel, gbc, "Username:", userUsernameField, 0);
        addFormField(formPanel, gbc, "Password:", userPasswordField, 1);
        addFormField(formPanel, gbc, "Role:", userRoleComboBox, 2);
        addFormField(formPanel, gbc, "Full Name:", userNameField, 3);
        addFormField(formPanel, gbc, "Email:", userEmailField, 4);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(CARD_COLOR);
        
        addUserButton = createStyledButton("Add User", PRIMARY_COLOR);
        updateUserButton = createStyledButton("Update User", SECONDARY_COLOR);
        deleteUserButton = createStyledButton("Delete User", ERROR_COLOR);
        clearUserFormButton = createStyledButton("Clear Form", new Color(120, 120, 120));
        
        buttonPanel.add(addUserButton);
        buttonPanel.add(updateUserButton);
        buttonPanel.add(deleteUserButton);
        buttonPanel.add(clearUserFormButton);
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        
        // Table panel
        String[] userColumns = {"ID", "Username", "Role", "Name", "Email"};
        usersTableModel = new DefaultTableModel(userColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersTableModel);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        usersTable.setRowHeight(30);
        usersTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane tableScrollPane = new JScrollPane(usersTable);
        tableScrollPane.setBorder(new CompoundBorder(
            new MatteBorder(1, 1, 1, 1, new Color(220, 220, 220)),
            new EmptyBorder(0, 0, 0, 0)
        ));
        
        // Add panels to content panel
        contentPanel.add(formPanel, BorderLayout.NORTH);
        contentPanel.add(tableScrollPane, BorderLayout.CENTER);
        
        panel.add(contentPanel, BorderLayout.CENTER);
        
        // Add action listeners
        addUserButton.addActionListener(e -> addUser());
        updateUserButton.addActionListener(e -> updateUser());
        deleteUserButton.addActionListener(e -> deleteUser());
        clearUserFormButton.addActionListener(e -> clearUserForm());
        
        usersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && usersTable.getSelectedRow() != -1) {
                selectUser(usersTable.getSelectedRow());
            }
        });
        
        return panel;
    }
    
    private JPanel createReportsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("Reports");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_COLOR);
        titlePanel.add(titleLabel, BorderLayout.WEST);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Reports panel
        JPanel reportsPanel = new JPanel(new GridBagLayout());
        reportsPanel.setBackground(CARD_COLOR);
        reportsPanel.setBorder(new CompoundBorder(
            new MatteBorder(1, 1, 1, 1, new Color(220, 220, 220)),
            new EmptyBorder(30, 30, 30, 30)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel reportsLabel = new JLabel("Generate Reports");
        reportsLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        reportsLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        reportsPanel.add(reportsLabel, gbc);
        
        bookReportButton = createStyledButton("Books Report", PRIMARY_COLOR);
        loanReportButton = createStyledButton("Loans Report", SECONDARY_COLOR);
        overdueReportButton = createStyledButton("Overdue Books Report", new Color(220, 100, 100));
        
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        reportsPanel.add(bookReportButton, gbc);
        
        gbc.gridx = 1;
        reportsPanel.add(loanReportButton, gbc);
        
        gbc.gridy = 2;
        gbc.gridx = 0;
        reportsPanel.add(overdueReportButton, gbc);
        
        panel.add(reportsPanel, BorderLayout.CENTER);
        
        // Add action listeners
        bookReportButton.addActionListener(e -> generateBookReport());
        loanReportButton.addActionListener(e -> generateLoanReport());
        overdueReportButton.addActionListener(e -> generateOverdueReport());
        
        return panel;
    }
    
    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_COLOR);
        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        field.setPreferredSize(new Dimension(250, 40));
        return field;
    }
    
    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_COLOR);
        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        field.setPreferredSize(new Dimension(250, 40));
        field.setEchoChar('•');
        return field;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 40));
        
        button.setUI(new BasicButtonUI() {
            public void update(Graphics g, JComponent c, Object model) {
                if (c.isOpaque()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    /*
                    if (model.isPressed()) {
                        g2.setColor(bgColor.darker());
                    } else if (model.isRollover()) {
                        g2.setColor(bgColor.brighter());
                    } else {
                        g2.setColor(bgColor);
                    }
                    */
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 8, 8);
                    g2.dispose();
                }
                paint(g, c);
            }
        });
        
        return button;
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_COLOR);
        
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(label, gbc);
        
        gbc.gridx = 1;
        panel.add(field, gbc);
    }
    
    private void switchTab(String tabName) {
        switch (tabName) {
            case "Book Management":
                tabbedPane.setSelectedIndex(0);
                break;
            case "User Management":
                tabbedPane.setSelectedIndex(1);
                break;
            case "Reports":
                tabbedPane.setSelectedIndex(2);
                break;
        }
    }
    
    private void loadInitialData() {
        loadBooks();
        loadUsers();
    }
    
    // Database operations (same as original)
    private void loadBooks() {
        booksTableModel.setRowCount(0);
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM books")) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("isbn"),
                    rs.getInt("quantity"),
                    rs.getString("category"),
                    rs.getBoolean("available") ? "Yes" : "No"
                };
                booksTableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addBook() {
        try {
            String title = bookTitleField.getText();
            String author = bookAuthorField.getText();
            String isbn = bookIsbnField.getText();
            int quantity = Integer.parseInt(bookQuantityField.getText());
            String category = bookCategoryField.getText();
            
            if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String query = "INSERT INTO books (title, author, isbn, quantity, category, available) VALUES (?, ?, ?, ?, ?, ?)";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, title);
                stmt.setString(2, author);
                stmt.setString(3, isbn);
                stmt.setInt(4, quantity);
                stmt.setString(5, category);
                stmt.setBoolean(6, quantity > 0);
                
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "Book added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearBookForm();
                    loadBooks();
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantity must be a number", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding book: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateBook() {
        int selectedRow = booksTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to update", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            int id = (int) booksTable.getValueAt(selectedRow, 0);
            String title = bookTitleField.getText();
            String author = bookAuthorField.getText();
            String isbn = bookIsbnField.getText();
            int quantity = Integer.parseInt(bookQuantityField.getText());
            String category = bookCategoryField.getText();
            
            if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String query = "UPDATE books SET title = ?, author = ?, isbn = ?, quantity = ?, category = ?, available = ? WHERE id = ?";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, title);
                stmt.setString(2, author);
                stmt.setString(3, isbn);
                stmt.setInt(4, quantity);
                stmt.setString(5, category);
                stmt.setBoolean(6, quantity > 0);
                stmt.setInt(7, id);
                
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "Book updated successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearBookForm();
                    loadBooks();
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantity must be a number", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating book: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteBook() {
        int selectedRow = booksTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int id = (int) booksTable.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this book?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String query = "DELETE FROM books WHERE id = ?";
                
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setInt(1, id);
                    
                    int result = stmt.executeUpdate();
                    
                    if (result > 0) {
                        JOptionPane.showMessageDialog(this, "Book deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearBookForm();
                        loadBooks();
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting book: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void selectBook(int row) {
        bookTitleField.setText((String) booksTable.getValueAt(row, 1));
        bookAuthorField.setText((String) booksTable.getValueAt(row, 2));
        bookIsbnField.setText((String) booksTable.getValueAt(row, 3));
        bookQuantityField.setText(String.valueOf(booksTable.getValueAt(row, 4)));
        bookCategoryField.setText((String) booksTable.getValueAt(row, 5));
    }
    
    private void clearBookForm() {
        bookTitleField.setText("");
        bookAuthorField.setText("");
        bookIsbnField.setText("");
        bookQuantityField.setText("");
        bookCategoryField.setText("");
        booksTable.clearSelection();
    }
    
    private void loadUsers() {
        usersTableModel.setRowCount(0);
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("name"),
                    rs.getString("email")
                };
                usersTableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addUser() {
        try {
            String username = userUsernameField.getText();
            String password = userPasswordField.getText();
            String role = (String) userRoleComboBox.getSelectedItem();
            String name = userNameField.getText();
            String email = userEmailField.getText();
            
            if (username.isEmpty() || password.isEmpty() || name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String query = "INSERT INTO users (username, password, role, name, email) VALUES (?, ?, ?, ?, ?)";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                stmt.setString(3, role);
                stmt.setString(4, name);
                stmt.setString(5, email);
                
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "User added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearUserForm();
                    loadUsers();
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateUser() {
        int selectedRow = usersTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to update", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            int id = (int) usersTable.getValueAt(selectedRow, 0);
            String username = userUsernameField.getText();
            String password = userPasswordField.getText();
            String role = (String) userRoleComboBox.getSelectedItem();
            String name = userNameField.getText();
            String email = userEmailField.getText();
            
            if (username.isEmpty() || name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String query;
            if (password.isEmpty()) {
                query = "UPDATE users SET username = ?, role = ?, name = ?, email = ? WHERE id = ?";
            } else {
                query = "UPDATE users SET username = ?, password = ?, role = ?, name = ?, email = ? WHERE id = ?";
            }
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, username);
                
                if (password.isEmpty()) {
                    stmt.setString(2, role);
                    stmt.setString(3, name);
                    stmt.setString(4, email);
                    stmt.setInt(5, id);
                } else {
                    stmt.setString(2, password);
                    stmt.setString(3, role);
                    stmt.setString(4, name);
                    stmt.setString(5, email);
                    stmt.setInt(6, id);
                }
                
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "User updated successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearUserForm();
                    loadUsers();
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteUser() {
        int selectedRow = usersTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int id = (int) usersTable.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String query = "DELETE FROM users WHERE id = ?";
                
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setInt(1, id);
                    
                    int result = stmt.executeUpdate();
                    
                    if (result > 0) {
                        JOptionPane.showMessageDialog(this, "User deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearUserForm();
                        loadUsers();
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void selectUser(int row) {
        userUsernameField.setText((String) usersTable.getValueAt(row, 1));
        userPasswordField.setText("");
        userRoleComboBox.setSelectedItem((String) usersTable.getValueAt(row, 2));
        userNameField.setText((String) usersTable.getValueAt(row, 3));
        userEmailField.setText((String) usersTable.getValueAt(row, 4));
    }
    
    private void clearUserForm() {
        userUsernameField.setText("");
        userPasswordField.setText("");
        userRoleComboBox.setSelectedIndex(0);
        userNameField.setText("");
        userEmailField.setText("");
        usersTable.clearSelection();
    }
    
    private void generateBookReport() {
        try {
            StringBuilder report = new StringBuilder();
            report.append("BOOKS REPORT\n");
            report.append("============\n");
            report.append("Generated on: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append("\n\n");
            
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM books ORDER BY title")) {
                
                report.append(String.format("%-5s %-30s %-20s %-15s %-8s %-15s %-10s\n", 
                        "ID", "Title", "Author", "ISBN", "Qty", "Category", "Available"));
                    report.append("=".repeat(100)).append("\n");
                    
                    int totalBooks = 0;
                    int availableBooks = 0;
                    
                    while (rs.next()) {
                        totalBooks++;
                        boolean available = rs.getBoolean("available");
                        if (available) availableBooks++;
                        
                        report.append(String.format("%-5d %-30s %-20s %-15s %-8d %-15s %-10s\n",
                            rs.getInt("id"),
                            truncate(rs.getString("title"), 30),
                            truncate(rs.getString("author"), 20),
                            rs.getString("isbn"),
                            rs.getInt("quantity"),
                            truncate(rs.getString("category"), 15),
                            available ? "Yes" : "No"));
                    }
                    
                    report.append("\n").append("=".repeat(100)).append("\n");
                    report.append("SUMMARY:\n");
                    report.append("Total Books: ").append(totalBooks).append("\n");
                    report.append("Available Books: ").append(availableBooks).append("\n");
                    report.append("Unavailable Books: ").append(totalBooks - availableBooks).append("\n");
                }
                
                showReportDialog("Books Report", report.toString());
                
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, 
                    "Error generating books report: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private void generateLoanReport() {
            try {
                StringBuilder report = new StringBuilder();
                report.append("LOANS REPORT\n");
                report.append("============\n");
                report.append("Generated on: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append("\n\n");
                
                String query = "SELECT l.*, b.title, b.author, u.name as user_name, u.email " +
                              "FROM loans l " +
                              "JOIN books b ON l.book_id = b.id " +
                              "JOIN users u ON l.user_id = u.id " +
                              "ORDER BY l.issue_date DESC";
                
                try (Connection conn = DBConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(query)) {
                    
                    report.append(String.format("%-5s %-20s %-20s %-20s %-12s %-12s %-12s %-10s\n", 
                        "ID", "Book Title", "Author", "Borrower", "Issue Date", "Due Date", "Return Date", "Returned"));
                    report.append("=".repeat(120)).append("\n");
                    
                    int totalLoans = 0;
                    int activeLoans = 0;
                    double totalFines = 0;
                    
                    while (rs.next()) {
                        totalLoans++;
                        boolean returned = rs.getBoolean("returned");
                        if (!returned) activeLoans++;
                        
                        double fine = rs.getDouble("fine");
                        totalFines += fine;
                        
                        String returnDate = rs.getDate("return_date") != null ? 
                            rs.getDate("return_date").toString() : "Not returned";
                        
                        report.append(String.format("%-5d %-20s %-20s %-20s %-12s %-12s %-12s %-10s\n",
                            rs.getInt("id"),
                            truncate(rs.getString("title"), 20),
                            truncate(rs.getString("author"), 20),
                            truncate(rs.getString("user_name"), 20),
                            rs.getDate("issue_date").toString(),
                            rs.getDate("due_date").toString(),
                            truncate(returnDate, 12),
                            returned ? "Yes" : "No"));
                    }
                    
                    report.append("\n").append("=".repeat(120)).append("\n");
                    report.append("SUMMARY:\n");
                    report.append("Total Loans: ").append(totalLoans).append("\n");
                    report.append("Active Loans: ").append(activeLoans).append("\n");
                    report.append("Returned Loans: ").append(totalLoans - activeLoans).append("\n");
                    report.append("Total Fines Collected: $").append(String.format("%.2f", totalFines)).append("\n");
                }
                
                showReportDialog("Loans Report", report.toString());
                
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, 
                    "Error generating loans report: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private void generateOverdueReport() {
            try {
                StringBuilder report = new StringBuilder();
                report.append("OVERDUE BOOKS REPORT\n");
                report.append("====================\n");
                report.append("Generated on: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append("\n\n");
                
                String query = "SELECT l.*, b.title, b.author, u.name as user_name, u.email, u.username " +
                              "FROM loans l " +
                              "JOIN books b ON l.book_id = b.id " +
                              "JOIN users u ON l.user_id = u.id " +
                              "WHERE l.returned = false AND l.due_date < CURDATE() " +
                              "ORDER BY l.due_date ASC";
                
                try (Connection conn = DBConnection.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(query)) {
                    
                    report.append(String.format("%-5s %-25s %-20s %-20s %-15s %-12s %-8s %-20s\n", 
                        "ID", "Book Title", "Author", "Borrower", "Username", "Due Date", "Days Late", "Email"));
                    report.append("=".repeat(130)).append("\n");
                    
                    int overdueCount = 0;
                    double totalOverdueFines = 0;
                    
                    while (rs.next()) {
                        overdueCount++;
                        
                        Date dueDate = rs.getDate("due_date");
                        Date currentDate = new Date();
                        long diffInMillies = currentDate.getTime() - dueDate.getTime();
                        long daysLate = diffInMillies / (1000 * 60 * 60 * 24);
                        
                        double fine = daysLate * 0.50;
                        totalOverdueFines += fine;
                        
                        report.append(String.format("%-5d %-25s %-20s %-20s %-15s %-12s %-8d %-20s\n",
                            rs.getInt("id"),
                            truncate(rs.getString("title"), 25),
                            truncate(rs.getString("author"), 20),
                            truncate(rs.getString("user_name"), 20),
                            truncate(rs.getString("username"), 15),
                            dueDate.toString(),
                            daysLate,
                            truncate(rs.getString("email"), 20)));
                    }
                    
                    if (overdueCount == 0) {
                        report.append("No overdue books found.\n");
                    } else {
                        report.append("\n").append("=".repeat(130)).append("\n");
                        report.append("SUMMARY:\n");
                        report.append("Total Overdue Books: ").append(overdueCount).append("\n");
                        report.append("Total Potential Fines: $").append(String.format("%.2f", totalOverdueFines)).append("\n");
                    }
                }
                
                showReportDialog("Overdue Books Report", report.toString());
                
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, 
                    "Error generating overdue report: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private void showReportDialog(String title, String reportContent) {
            JDialog reportDialog = new JDialog(this, title, true);
            reportDialog.setSize(800, 600);
            reportDialog.setLocationRelativeTo(this);
            
            JTextArea textArea = new JTextArea(reportContent);
            textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            textArea.setEditable(false);
            textArea.setCaretPosition(0);
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            JButton saveButton = createStyledButton("Save Report", PRIMARY_COLOR);
            JButton printButton = createStyledButton("Print Report", SECONDARY_COLOR);
            JButton closeButton = createStyledButton("Close", new Color(120, 120, 120));
            
            saveButton.addActionListener(e -> saveReportToFile(title, reportContent));
            printButton.addActionListener(e -> printReport(reportContent));
            closeButton.addActionListener(e -> reportDialog.dispose());
            
            buttonPanel.add(saveButton);
            buttonPanel.add(printButton);
            buttonPanel.add(closeButton);
            
            reportDialog.setLayout(new BorderLayout());
            reportDialog.add(scrollPane, BorderLayout.CENTER);
            reportDialog.add(buttonPanel, BorderLayout.SOUTH);
            
            reportDialog.setVisible(true);
        }
        
        private void saveReportToFile(String title, String content) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Report");
            fileChooser.setSelectedFile(new File(title.replaceAll("\\s+", "_") + ".txt"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                
                try (PrintWriter writer = new PrintWriter(new FileWriter(fileToSave))) {
                    writer.println(content);
                    JOptionPane.showMessageDialog(this, 
                        "Report saved successfully to: " + fileToSave.getAbsolutePath(), 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, 
                        "Error saving report: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        
        private void printReport(String content) {
            try {
                JTextArea textArea = new JTextArea(content);
                textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
                
                boolean complete = textArea.print();
                
                if (complete) {
                    JOptionPane.showMessageDialog(this, 
                        "Report sent to printer successfully", 
                        "Print Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Printing was cancelled", 
                        "Print Cancelled", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error printing report: " + e.getMessage(), 
                    "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        // Utility method to truncate strings for report formatting
        private String truncate(String str, int length) {
            if (str == null) return "";
            if (str.length() <= length) return str;
            return str.substring(0, length - 3) + "...";
        }
       
    }