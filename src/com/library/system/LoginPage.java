package com.library.system;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.plaf.basic.BasicTextFieldUI;

public class LoginPage extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JPanel mainPanel;
    private JLabel statusLabel;
    private Timer animationTimer;
    private int animationFrame = 0;
    private boolean isLoading = false;
    private JPanel loadingPanel;
    
    // Custom colors
    private final Color PRIMARY_COLOR = new Color(64, 128, 255);
    private final Color SECONDARY_COLOR = new Color(100, 150, 255);
    private final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color TEXT_COLOR = new Color(51, 51, 51);
    private final Color PLACEHOLDER_COLOR = new Color(150, 150, 150);
    private final Color SUCCESS_COLOR = new Color(46, 160, 67);
    private final Color ERROR_COLOR = new Color(220, 53, 69);
    
    public LoginPage() {
        initializeFrame();
        createComponents();
        setupLayout();
        addEventListeners();
        startBackgroundAnimation();
    }
    
    private void initializeFrame() {
        setTitle("Library Management System - Login");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 500, 650, 20, 20));
        
        // Set background
        getContentPane().setBackground(BACKGROUND_COLOR);
    }
    
    private void createComponents() {
        // Main panel with gradient background
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Animated gradient background
                int offset = (int) (Math.sin(animationFrame * 0.02) * 20);
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(240, 248, 255),
                    getWidth(), getHeight() + offset, new Color(230, 240, 255)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Floating circles animation
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                for (int i = 0; i < 5; i++) {
                    int x = (int) (50 + i * 80 + Math.sin(animationFrame * 0.01 + i) * 30);
                    int y = (int) (50 + i * 100 + Math.cos(animationFrame * 0.015 + i) * 40);
                    int size = 60 + i * 20;
                    g2d.setColor(new Color(PRIMARY_COLOR.getRed(), PRIMARY_COLOR.getGreen(), PRIMARY_COLOR.getBlue(), 30));
                    g2d.fillOval(x, y, size, size);
                }
                g2d.dispose();
            }
        };
        mainPanel.setOpaque(false);
        
        // Create custom text fields
        usernameField = createStyledTextField("Enter username");
        passwordField = createStyledPasswordField("Enter password");
        
        // Create login button with hover effects
        loginButton = createStyledButton("LOGIN");
        
        // Status label for feedback
        statusLabel = new JLabel("", JLabel.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_COLOR);
        
        // Loading panel
        loadingPanel = createLoadingPanel();
    }
    
    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Draw border with focus effect
                if (isFocusOwner()) {
                    g2d.setColor(PRIMARY_COLOR);
                    g2d.setStroke(new BasicStroke(2));
                } else {
                    g2d.setColor(new Color(220, 220, 220));
                    g2d.setStroke(new BasicStroke(1));
                }
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_COLOR);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        field.setOpaque(false);
        
        // Placeholder functionality
        addPlaceholderBehavior(field, placeholder);
        
        return field;
    }
    
    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw rounded background
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Draw border with focus effect
                if (isFocusOwner()) {
                    g2d.setColor(PRIMARY_COLOR);
                    g2d.setStroke(new BasicStroke(2));
                } else {
                    g2d.setColor(new Color(220, 220, 220));
                    g2d.setStroke(new BasicStroke(1));
                }
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_COLOR);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        field.setOpaque(false);
        field.setEchoChar('•');
        
        // Placeholder functionality for password field
        addPasswordPlaceholderBehavior(field, placeholder);
        
        return field;
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            private boolean isHovered = false;
            private Timer hoverTimer;
            private float hoverAlpha = 0f;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background
                GradientPaint gradient;
                if (isHovered) {
                    gradient = new GradientPaint(0, 0, SECONDARY_COLOR, 0, getHeight(), PRIMARY_COLOR);
                } else {
                    gradient = new GradientPaint(0, 0, PRIMARY_COLOR, 0, getHeight(), SECONDARY_COLOR);
                }
                
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Add hover glow effect
                if (isHovered && hoverAlpha > 0) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hoverAlpha * 0.3f));
                    g2d.setColor(Color.WHITE);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                }
                
                g2d.dispose();
                super.paintComponent(g);
            }
            
            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        isHovered = true;
                        if (hoverTimer != null) hoverTimer.stop();
                        hoverTimer = new Timer(20, ev -> {
                            hoverAlpha = Math.min(1f, hoverAlpha + 0.1f);
                            repaint();
                            if (hoverAlpha >= 1f) hoverTimer.stop();
                        });
                        hoverTimer.start();
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        isHovered = false;
                        if (hoverTimer != null) hoverTimer.stop();
                        hoverTimer = new Timer(20, ev -> {
                            hoverAlpha = Math.max(0f, hoverAlpha - 0.1f);
                            repaint();
                            if (hoverAlpha <= 0f) hoverTimer.stop();
                        });
                        hoverTimer.start();
                    }
                });
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(200, 50));
        
        return button;
    }
    
    private JPanel createLoadingPanel() {
        JPanel panel = new JPanel() {
            private int spinAngle = 0;
            private Timer spinTimer;
            
            {
                spinTimer = new Timer(50, e -> {
                    spinAngle += 10;
                    if (spinAngle >= 360) spinAngle = 0;
                    repaint();
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (isLoading) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    int centerX = getWidth() / 2;
                    int centerY = getHeight() / 2;
                    int radius = 15;
                    
                    g2d.translate(centerX, centerY);
                    g2d.rotate(Math.toRadians(spinAngle));
                    
                    for (int i = 0; i < 8; i++) {
                        float alpha = 1f - (i * 0.1f);
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                        g2d.setColor(PRIMARY_COLOR);
                        g2d.fillOval(radius, -2, 4, 4);
                        g2d.rotate(Math.toRadians(45));
                    }
                    
                    g2d.dispose();
                    
                    if (!spinTimer.isRunning()) spinTimer.start();
                } else if (spinTimer != null && spinTimer.isRunning()) {
                    spinTimer.stop();
                }
            }
            
            @Override
            public void setVisible(boolean visible) {
                super.setVisible(visible);
                if (visible && !spinTimer.isRunning()) {
                    spinTimer.start();
                } else if (!visible && spinTimer.isRunning()) {
                    spinTimer.stop();
                }
            }
        };
        
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(50, 50));
        return panel;
    }
    
    private void addPlaceholderBehavior(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(PLACEHOLDER_COLOR);
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_COLOR);
                }
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(PLACEHOLDER_COLOR);
                }
            }
        });
    }
    
    private void addPasswordPlaceholderBehavior(JPasswordField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(PLACEHOLDER_COLOR);
        field.setEchoChar((char) 0);
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (String.valueOf(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_COLOR);
                    field.setEchoChar('•');
                }
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getPassword().length == 0) {
                    field.setText(placeholder);
                    field.setForeground(PLACEHOLDER_COLOR);
                    field.setEchoChar((char) 0);
                }
            }
        });
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);
        
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Close button
        JButton closeButton = new JButton("×");
        closeButton.setFont(new Font("Arial", Font.BOLD, 20));
        closeButton.setForeground(Color.GRAY);
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> System.exit(0));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setOpaque(false);
        topPanel.add(closeButton);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.insets = new Insets(10, 0, 0, 10);
        mainPanel.add(topPanel, gbc);
        
        
        // Logo/Title area
        JLabel logoLabel = new JLabel("LMS");
        logoLabel.setFont(new Font("Arial", Font.PLAIN, 48));
        gbc.gridy = 1; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 0, 10, 0);
        mainPanel.add(logoLabel, gbc);
        
        
        JLabel titleLabel = new JLabel("Library Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_COLOR);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        mainPanel.add(titleLabel, gbc);
        
        JLabel subtitleLabel = new JLabel("Sign in to your account");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(PLACEHOLDER_COLOR);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 40, 0);
        mainPanel.add(subtitleLabel, gbc);
        
        // Username field
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        usernameLabel.setForeground(TEXT_COLOR);
        gbc.gridy = 4; gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 5, 0);
        mainPanel.add(usernameLabel, gbc);
        
        gbc.gridy = 5; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 20, 0);
        mainPanel.add(usernameField, gbc);
        
        // Password field
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passwordLabel.setForeground(TEXT_COLOR);
        gbc.gridy = 6; gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 5, 0);
        mainPanel.add(passwordLabel, gbc);
        
        gbc.gridy = 7; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 30, 0);
        mainPanel.add(passwordField, gbc);
        
        // Login button
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 20, 0);
        mainPanel.add(loginButton, gbc);
        
        // Loading panel (initially hidden)
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 10, 0);
        mainPanel.add(loadingPanel, gbc);
        loadingPanel.setVisible(false);
        
        // Status label
        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 20, 0);
        mainPanel.add(statusLabel, gbc);
    }
    
    private void addEventListeners() {
        // Login button action with animation
        loginButton.addActionListener(e -> performLogin());
        
        // Enter key press handling
        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> performLogin());
    }
    
    private void startBackgroundAnimation() {
        animationTimer = new Timer(50, e -> {
            animationFrame++;
            mainPanel.repaint();
        });
        animationTimer.start();
    }
    
    private void performLogin() {
        if (isLoading) return;
        
        String username = usernameField.getText();
        String password = String.valueOf(passwordField.getPassword());
        
        // Validate input
        if (username.equals("Enter username") || username.trim().isEmpty()) {
            showMessage("Please enter your username", ERROR_COLOR);
            usernameField.requestFocus();
            return;
        }
        
        if (password.equals("Enter password") || password.trim().isEmpty()) {
            showMessage("Please enter your password", ERROR_COLOR);
            passwordField.requestFocus();
            return;
        }
        
        // Start loading animation
        startLoading();
        
        // Simulate authentication delay with SwingWorker
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                Thread.sleep(1500); // Simulate network delay
                return authenticateUser(username, password);
            }
            
            @Override
            protected void done() {
                try {
                    boolean authenticated = get();
                    stopLoading();
                    
                    if (authenticated) {
                        showMessage("Login successful! Redirecting...", SUCCESS_COLOR);
                        
                        // Delayed redirect with fade effect
                        Timer redirectTimer = new Timer(1000, ev -> {
                            try {
                                User user = getUserByUsername(username);
                                if (user.getRole().equals("admin")) {
                                    AdminDashboard adminDashboard = new AdminDashboard(user);
                                    adminDashboard.setVisible(true);
                                    dispose();
                                } else {
                                    UserDashboard userDashboard = new UserDashboard(user);
                                    userDashboard.setVisible(true);
                                    dispose();
                                }
                            } catch (SQLException ex) {
                                showMessage("Database error: " + ex.getMessage(), ERROR_COLOR);
                            }
                        });
                        redirectTimer.setRepeats(false);
                        redirectTimer.start();
                        
                    } else {
                        showMessage("Invalid username or password", ERROR_COLOR);
                        // Shake animation for error
                        shakeWindow();
                    }
                } catch (Exception ex) {
                    stopLoading();
                    showMessage("Connection error. Please try again.", ERROR_COLOR);
                    shakeWindow();
                }
            }
        };
        
        worker.execute();
    }
    
    private void startLoading() {
        isLoading = true;
        loginButton.setEnabled(false);
        loginButton.setText("SIGNING IN...");
        loadingPanel.setVisible(true);
        statusLabel.setText("");
    }
    
    private void stopLoading() {
        isLoading = false;
        loginButton.setEnabled(true);
        loginButton.setText("LOGIN");
        loadingPanel.setVisible(false);
    }
    
    private void showMessage(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
        
        // Fade in animation
        Timer fadeTimer = new Timer(50, null);
        fadeTimer.addActionListener(e -> {
            float alpha = statusLabel.getForeground().getAlpha() / 255f;
            if (alpha < 1f) {
                alpha += 0.1f;
                Color newColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(alpha * 255));
                statusLabel.setForeground(newColor);
            } else {
                fadeTimer.stop();
            }
        });
        fadeTimer.start();
    }
    
    private void shakeWindow() {
        Point originalLocation = getLocation();
        Timer shakeTimer = new Timer(50, null);
        int[] shakeSequence = {-5, 5, -3, 3, -1, 1, 0};
        int[] shakeIndex = {0};
        
        shakeTimer.addActionListener(e -> {
            if (shakeIndex[0] < shakeSequence.length) {
                setLocation(originalLocation.x + shakeSequence[shakeIndex[0]], originalLocation.y);
                shakeIndex[0]++;
            } else {
                setLocation(originalLocation);
                shakeTimer.stop();
            }
        });
        shakeTimer.start();
    }
    
    private boolean authenticateUser(String username, String password) throws SQLException {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password); // In a real app, use password hashing
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    private User getUserByUsername(String username) throws SQLException {
        String query = "SELECT * FROM users WHERE username = ?";
        User user = new User();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setRole(rs.getString("role"));
                    user.setName(rs.getString("name"));
                    user.setEmail(rs.getString("email"));
                }
            }
        }
        
        return user;
    }
}