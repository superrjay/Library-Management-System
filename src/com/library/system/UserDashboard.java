package com.library.system;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.util.*;

public class UserDashboard extends JFrame {
    private static final long serialVersionUID = 1L;
    
    // Enhanced modern color palette with gradients
    private static final Color PRIMARY_COLOR = new Color(99, 102, 241); // Indigo
    private static final Color PRIMARY_HOVER = new Color(79, 70, 229);
    private static final Color SECONDARY_COLOR = new Color(107, 114, 128); // Gray
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94); // Green
    private static final Color DANGER_COLOR = new Color(239, 68, 68); // Red
    private static final Color BACKGROUND_COLOR = new Color(249, 250, 251); // Light gray
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(75, 85, 99);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color ACCENT_COLOR = new Color(168, 85, 247); // Purple accent
    
    private User currentUser;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    
    // Animation components
    private Timer backgroundAnimationTimer;
    private int animationFrame = 0;
    private Timer fadeTimer;
    private float cardOpacity = 0f;
    
    // Navigation with hover animations
    private JPanel navigationPanel;
    private JButton[] navButtons;
    private String[] navLabels = {"Search Books", "My Books", "Profile"};
    private int activeNavIndex = 0;
    private Timer[] navHoverTimers = new Timer[3];
    private float[] navHoverAlpha = new float[3];
    
    // Enhanced components with animations
    private JTextField searchField;
    private JComboBox<String> searchTypeComboBox;
    private JButton searchButton;
    private JTable booksTable;
    private DefaultTableModel booksTableModel;
    private JButton borrowButton;
    
    // My Books components
    private JTable myBooksTable;
    private DefaultTableModel myBooksTableModel;
    private JButton returnButton;
    
    // Profile components
    private JTextField nameField, emailField;
    private JPasswordField passwordField;
    private JButton updateProfileButton;
    
    // Loading animation
    private JPanel loadingOverlay;
    private boolean isLoading = false;
    
    public UserDashboard(User user) {
        this.currentUser = user;
        
        // Enhanced window setup with rounded corners
        setTitle("Library Management System");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 1200, 800, 20, 20));
        setBackground(BACKGROUND_COLOR);
        
        // Apply modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        initializeUI();
        startAnimations();
        
        // Show search books by default with fade-in
        showPanel("search");
        fadeInCard();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout());
        
        // Animated header with gradient
        add(createEnhancedHeader(), BorderLayout.NORTH);
        
        // Main content area with glass effect
        JPanel contentWrapper = createAnimatedContentWrapper();
        
        // Enhanced navigation with hover effects
        contentWrapper.add(createEnhancedNavigation(), BorderLayout.WEST);
        
        // Main content with card animations
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Subtle animated background pattern
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                for (int i = 0; i < 3; i++) {
                    int x = (int) (100 + i * 300 + Math.sin(animationFrame * 0.01 + i) * 20);
                    int y = (int) (100 + i * 200 + Math.cos(animationFrame * 0.012 + i) * 30);
                    int size = 80 + i * 20;
                    g2d.setColor(PRIMARY_COLOR);
                    g2d.fillOval(x, y, size, size);
                }
                g2d.dispose();
            }
        };
        mainContentPanel.setBackground(BACKGROUND_COLOR);
        
        mainContentPanel.add(createEnhancedSearchPanel(), "search");
        mainContentPanel.add(createEnhancedMyBooksPanel(), "mybooks");
        mainContentPanel.add(createEnhancedProfilePanel(), "profile");
        
        contentWrapper.add(mainContentPanel, BorderLayout.CENTER);
        add(contentWrapper, BorderLayout.CENTER);
        
        // Loading overlay
        loadingOverlay = createLoadingOverlay();
        setGlassPane(loadingOverlay);
    }
    
    private JPanel createAnimatedContentWrapper() {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Animated gradient background
                int offset = (int) (Math.sin(animationFrame * 0.01) * 15);
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(249, 250, 251),
                    getWidth(), getHeight() + offset, new Color(243, 244, 246)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        wrapper.setBorder(new EmptyBorder(0, 24, 24, 24));
        return wrapper;
    }
    
    private JPanel createEnhancedHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient header background
                GradientPaint gradient = new GradientPaint(
                    0, 0, Color.WHITE,
                    0, getHeight(), new Color(248, 250, 252)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Subtle bottom shadow
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2d.setColor(Color.BLACK);
                g2d.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2d.dispose();
            }
        };
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        
        // Enhanced logo and title with animation
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);
        
        JLabel logoLabel = new JLabel("📚") {
            private float bounce = 0f;
            private Timer bounceTimer;
            
            {
                bounceTimer = new Timer(50, e -> {
                    bounce += 0.2f;
                    int yOffset = (int) (Math.sin(bounce) * 3);
                    setBorder(new EmptyBorder(yOffset, 0, -yOffset, 12));
                    if (bounce > Math.PI * 2) bounce = 0f;
                });
                bounceTimer.start();
            }
        };
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        
        JLabel titleLabel = new JLabel("Library System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(TEXT_PRIMARY);
        
        leftPanel.add(logoLabel);
        leftPanel.add(titleLabel);
        
        // Enhanced user info and controls
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);
        
        // Close button with hover animation
        JButton closeButton = createAnimatedCloseButton();
        
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        welcomeLabel.setForeground(TEXT_SECONDARY);
        
        JButton logoutButton = createEnhancedButton("Logout", DANGER_COLOR, Color.WHITE);
        logoutButton.addActionListener(e -> logout());
        
        rightPanel.add(welcomeLabel);
        rightPanel.add(logoutButton);
        rightPanel.add(closeButton);
        
        header.add(leftPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JButton createAnimatedCloseButton() {
        JButton closeButton = new JButton("×") {
            private boolean isHovered = false;
            private float hoverAlpha = 0f;
            private Timer hoverTimer;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (isHovered) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hoverAlpha * 0.1f));
                    g2d.setColor(DANGER_COLOR);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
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
        closeButton.setFont(new Font("Arial", Font.BOLD, 18));
        closeButton.setForeground(TEXT_SECONDARY);
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.setPreferredSize(new Dimension(32, 32));
        closeButton.addActionListener(e -> System.exit(0));
        
        return closeButton;
    }
    
    private JPanel createEnhancedNavigation() {
        navigationPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass effect background
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Subtle border
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f));
                g2d.setColor(BORDER_COLOR);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2d.dispose();
            }
        };
        navigationPanel.setLayout(new BoxLayout(navigationPanel, BoxLayout.Y_AXIS));
        navigationPanel.setOpaque(false);
        navigationPanel.setBorder(new EmptyBorder(24, 0, 0, 24));
        navigationPanel.setPreferredSize(new Dimension(220, 0));
        
        navButtons = new JButton[navLabels.length];
        
        for (int i = 0; i < navLabels.length; i++) {
            final int index = i;
            String label = navLabels[i];
            String icon = getNavigationIcon(i);
            
            JButton navButton = createEnhancedNavButton(icon + "  " + label, index);
            navButton.addActionListener(e -> {
                setActiveNavigation(index);
                showPanel(getPanelName(index));
            });
            
            navButtons[i] = navButton;
            
            if (i > 0) {
                navigationPanel.add(Box.createVerticalStrut(8));
            }
            navigationPanel.add(navButton);
        }
        
        // Set initial active state
        setActiveNavigation(0);
        
        return navigationPanel;
    }
    
    private JButton createEnhancedNavButton(String text, int index) {
        JButton button = new JButton(text) {
            private boolean isHovered = false;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (index == activeNavIndex) {
                    // Active state with gradient
                    GradientPaint gradient = new GradientPaint(
                        0, 0, PRIMARY_COLOR,
                        0, getHeight(), PRIMARY_HOVER
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    
                    // Glow effect
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                    g2d.setColor(PRIMARY_COLOR);
                    g2d.fillRoundRect(-2, -2, getWidth() + 4, getHeight() + 4, 16, 16);
                } else if (isHovered) {
                    // Hover state with animated alpha
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, navHoverAlpha[index] * 0.1f));
                    g2d.setColor(PRIMARY_COLOR);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                }
                
                g2d.dispose();
                super.paintComponent(g);
            }
            
            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (index != activeNavIndex) {
                            isHovered = true;
                            if (navHoverTimers[index] != null) navHoverTimers[index].stop();
                            navHoverTimers[index] = new Timer(20, ev -> {
                                navHoverAlpha[index] = Math.min(1f, navHoverAlpha[index] + 0.1f);
                                repaint();
                                if (navHoverAlpha[index] >= 1f) navHoverTimers[index].stop();
                            });
                            navHoverTimers[index].start();
                        }
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (index != activeNavIndex) {
                            isHovered = false;
                            if (navHoverTimers[index] != null) navHoverTimers[index].stop();
                            navHoverTimers[index] = new Timer(20, ev -> {
                                navHoverAlpha[index] = Math.max(0f, navHoverAlpha[index] - 0.1f);
                                repaint();
                                if (navHoverAlpha[index] <= 0f) navHoverTimers[index].stop();
                            });
                            navHoverTimers[index].start();
                        }
                    }
                });
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(16, 20, 16, 20));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        
        return button;
    }
    
    private String getNavigationIcon(int index) {
        switch (index) {
            case 0: return "🔍";
            case 1: return "📖";
            case 2: return "👤";
            default: return "•";
        }
    }
    
    private String getPanelName(int index) {
        switch (index) {
            case 0: return "search";
            case 1: return "mybooks";
            case 2: return "profile";
            default: return "search";
        }
    }
    
    private void setActiveNavigation(int index) {
        for (int i = 0; i < navButtons.length; i++) {
            if (i == index) {
                navButtons[i].setForeground(Color.WHITE);
            } else {
                navButtons[i].setForeground(TEXT_SECONDARY);
            }
        }
        activeNavIndex = index;
        navigationPanel.repaint();
    }
    
    private void showPanel(String panelName) {
        cardLayout.show(mainContentPanel, panelName);
        
        // Refresh data when switching panels
        switch (panelName) {
            case "search":
                loadAllBooks();
                break;
            case "mybooks":
                loadBorrowedBooks();
                break;
        }
    }
    
    private JPanel createEnhancedSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        // Enhanced card with animations
        JPanel card = createAnimatedCard();
        card.setLayout(new BorderLayout());
        
        // Header with gradient text
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 32, 0));
        
        JLabel titleLabel = new JLabel("Search Books") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                // Gradient text effect
                GradientPaint gradient = new GradientPaint(
                    0, 0, TEXT_PRIMARY,
                    getWidth(), 0, PRIMARY_COLOR
                );
                g2d.setPaint(gradient);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = 0;
                int y = fm.getAscent();
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Enhanced search panel with glassmorphism
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass background for search area
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Border
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2d.setColor(BORDER_COLOR);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2d.dispose();
            }
        };
        searchPanel.setOpaque(false);
        searchPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        searchField = createEnhancedTextField("Search books...", 20);
        searchTypeComboBox = createEnhancedComboBox(new String[]{"Title", "Author", "Category", "ISBN"});
        searchButton = createEnhancedButton("Search", PRIMARY_COLOR, Color.WHITE);
        
        searchPanel.add(searchField);
        searchPanel.add(Box.createHorizontalStrut(16));
        searchPanel.add(new JLabel("in") {{ setForeground(TEXT_SECONDARY); setFont(new Font("Segoe UI", Font.BOLD, 14)); }});
        searchPanel.add(Box.createHorizontalStrut(12));
        searchPanel.add(searchTypeComboBox);
        searchPanel.add(Box.createHorizontalStrut(16));
        searchPanel.add(searchButton);
        
        // Enhanced books table
        String[] bookColumns = {"ID", "Title", "Author", "ISBN", "Category", "Available"};
        booksTableModel = new DefaultTableModel(bookColumns, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        booksTable = createEnhancedTable(booksTableModel);
        JScrollPane tableScrollPane = new JScrollPane(booksTable);
        styleEnhancedScrollPane(tableScrollPane);
        
        // Enhanced button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(24, 0, 0, 0));
        
        borrowButton = createEnhancedButton("Borrow Selected Book", SUCCESS_COLOR, Color.WHITE);
        buttonPanel.add(borrowButton);
        
        // Assemble card
        card.add(headerPanel, BorderLayout.NORTH);
        
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        contentPanel.add(searchPanel, BorderLayout.NORTH);
        contentPanel.add(Box.createVerticalStrut(24), BorderLayout.CENTER);
        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        tablePanel.add(buttonPanel, BorderLayout.SOUTH);
        
        contentPanel.add(tablePanel, BorderLayout.SOUTH);
        card.add(contentPanel, BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        
        // Event listeners
        searchButton.addActionListener(e -> searchBooks());
        borrowButton.addActionListener(e -> borrowBook());
        searchField.addActionListener(e -> searchBooks());
        
        return panel;
    }
    
    private JPanel createEnhancedMyBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        // Enhanced card
        JPanel card = createAnimatedCard();
        card.setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 32, 0));
        
        JLabel titleLabel = new JLabel("My Books") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                // Gradient text effect
                GradientPaint gradient = new GradientPaint(
                    0, 0, TEXT_PRIMARY,
                    getWidth(), 0, ACCENT_COLOR
                );
                g2d.setPaint(gradient);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = 0;
                int y = fm.getAscent();
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // My books table
        String[] myBookColumns = {"Loan ID", "Book Title", "Issue Date", "Due Date", "Status"};
        myBooksTableModel = new DefaultTableModel(myBookColumns, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        myBooksTable = createEnhancedTable(myBooksTableModel);
        JScrollPane tableScrollPane = new JScrollPane(myBooksTable);
        styleEnhancedScrollPane(tableScrollPane);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(24, 0, 0, 0));
        
        returnButton = createEnhancedButton("Return Selected Book", PRIMARY_COLOR, Color.WHITE);
        buttonPanel.add(returnButton);
        
        // Assemble card
        card.add(headerPanel, BorderLayout.NORTH);
        
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        contentPanel.add(tableScrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        card.add(contentPanel, BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        
        // Event listeners
        returnButton.addActionListener(e -> returnBook());
        
        return panel;
    }
    
    private JPanel createEnhancedProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        // Enhanced card
        JPanel card = createAnimatedCard();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(600, 500));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 40, 0));
        
        JLabel titleLabel = new JLabel("My Profile") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                // Gradient text effect
                GradientPaint gradient = new GradientPaint(
                    0, 0, TEXT_PRIMARY,
                    getWidth(), 0, SUCCESS_COLOR
                );
                g2d.setPaint(gradient);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = 0;
                int y = fm.getAscent();
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Profile form with glassmorphism
        JPanel formPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass background
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Border
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2d.setColor(BORDER_COLOR);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2d.dispose();
            }
        };
        formPanel.setOpaque(false);
        formPanel.setBorder(new EmptyBorder(32, 32, 32, 32));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Name field
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(TEXT_SECONDARY);
        formPanel.add(nameLabel, gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        nameField = createEnhancedTextField(currentUser.getName(), 20);
        formPanel.add(nameField, gbc);
        
        // Email field
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emailLabel.setForeground(TEXT_SECONDARY);
        formPanel.add(emailLabel, gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        emailField = createEnhancedTextField(currentUser.getEmail(), 20);
        formPanel.add(emailField, gbc);
        
        // Password field
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        JLabel passwordLabel = new JLabel("New Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passwordLabel.setForeground(TEXT_SECONDARY);
        formPanel.add(passwordLabel, gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        passwordField = createEnhancedPasswordField(20);
        formPanel.add(passwordField, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(24, 0, 0, 0));
        
        updateProfileButton = createEnhancedButton("Update Profile", PRIMARY_COLOR, Color.WHITE);
        buttonPanel.add(updateProfileButton);
        
        // Assemble card
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(formPanel, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);
        
        // Center the card
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.setOpaque(false);
        centerPanel.add(card);
        panel.add(centerPanel, BorderLayout.CENTER);
        
        // Event listeners
        updateProfileButton.addActionListener(e -> updateProfile());
        
        return panel;
    }
    
    // Enhanced UI Component Creation Methods
    
    private JPanel createAnimatedCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Card shadow with animation
                int shadowOffset = 2 + (int)(Math.sin(animationFrame * 0.01) * 2);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2d.setColor(Color.BLACK);
                g2d.fillRoundRect(shadowOffset, shadowOffset, getWidth() - shadowOffset, getHeight() - shadowOffset, 20, 20);
                
                // Card background with opacity animation
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, cardOpacity));
                g2d.setColor(CARD_COLOR);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Subtle border
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2d.setColor(BORDER_COLOR);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(32, 32, 32, 32));
        return card;
    }
    
    private JTextField createEnhancedTextField(String placeholder, int columns) {
        JTextField field = new JTextField(columns) {
            private boolean focused = false;
            private float focusAlpha = 0f;
            private Timer focusTimer;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                // Border with focus animation
                if (focused) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, focusAlpha));
                    g2d.setColor(PRIMARY_COLOR);
                    g2d.setStroke(new BasicStroke(2));
                } else {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                    g2d.setColor(BORDER_COLOR);
                    g2d.setStroke(new BasicStroke(1));
                }
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2d.dispose();
                
                super.paintComponent(g);
            }
            
            {
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        focused = true;
                        if (focusTimer != null) focusTimer.stop();
                        focusTimer = new Timer(20, ev -> {
                            focusAlpha = Math.min(1f, focusAlpha + 0.1f);
                            repaint();
                            if (focusAlpha >= 1f) focusTimer.stop();
                        });
                        focusTimer.start();
                    }
                    
                    @Override
                    public void focusLost(FocusEvent e) {
                        focused = false;
                        if (focusTimer != null) focusTimer.stop();
                        focusTimer = new Timer(20, ev -> {
                            focusAlpha = Math.max(0f, focusAlpha - 0.1f);
                            repaint();
                            if (focusAlpha <= 0f) focusTimer.stop();
                        });
                        focusTimer.start();
                    }
                });
            }
        };
        
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_PRIMARY);
        field.setBorder(new EmptyBorder(12, 16, 12, 16));
        field.setOpaque(false);
        field.setText(placeholder);
        
        return field;
    }
    
    private JPasswordField createEnhancedPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns) {
            private boolean focused = false;
            private float focusAlpha = 0f;
            private Timer focusTimer;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                // Border with focus animation
                if (focused) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, focusAlpha));
                    g2d.setColor(PRIMARY_COLOR);
                    g2d.setStroke(new BasicStroke(2));
                } else {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                    g2d.setColor(BORDER_COLOR);
                    g2d.setStroke(new BasicStroke(1));
                }
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2d.dispose();
                
                super.paintComponent(g);
            }
            
            {
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        focused = true;
                        if (focusTimer != null) focusTimer.stop();
                        focusTimer = new Timer(20, ev -> {
                            focusAlpha = Math.min(1f, focusAlpha + 0.1f);
                            repaint();
                            if (focusAlpha >= 1f) focusTimer.stop();
                        });
                        focusTimer.start();
                    }
                    
                    @Override
                    public void focusLost(FocusEvent e) {
                        focused = false;
                        if (focusTimer != null) focusTimer.stop();
                        focusTimer = new Timer(20, ev -> {
                            focusAlpha = Math.max(0f, focusAlpha - 0.1f);
                            repaint();
                            if (focusAlpha <= 0f) focusTimer.stop();
                        });
                        focusTimer.start();
                    }
                });
            }
        };
        
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_PRIMARY);
        field.setBorder(new EmptyBorder(12, 16, 12, 16));
        field.setOpaque(false);
        
        return field;
    }
    
    private JComboBox<String> createEnhancedComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<String>(items) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                // Border
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2d.setColor(BORDER_COLOR);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2d.dispose();
                
                super.paintComponent(g);
            }
        };
        
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBorder(new EmptyBorder(8, 12, 8, 12));
        comboBox.setOpaque(false);
        comboBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return comboBox;
    }
    
    private JButton createEnhancedButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text) {
            private boolean isHovered = false;
            private boolean isPressed = false;
            private float hoverAlpha = 0f;
            private Timer hoverTimer;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color currentBgColor = bgColor;
                if (isPressed) {
                    currentBgColor = bgColor.darker();
                } else if (isHovered) {
                    int r = Math.min(255, bgColor.getRed() + (int)(20 * hoverAlpha));
                    int g1 = Math.min(255, bgColor.getGreen() + (int)(20 * hoverAlpha));
                    int b = Math.min(255, bgColor.getBlue() + (int)(20 * hoverAlpha));
                    currentBgColor = new Color(r, g1, b);
                }
                
                // Button shadow
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f));
                g2d.setColor(Color.BLACK);
                g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 8, 8);
                
                // Button background with gradient
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                GradientPaint gradient = new GradientPaint(
                    0, 0, currentBgColor,
                    0, getHeight(), currentBgColor.darker()
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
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
                    
                    @Override
                    public void mousePressed(MouseEvent e) {
                        isPressed = true;
                        repaint();
                    }
                    
                    @Override
                    public void mouseReleased(MouseEvent e) {
                        isPressed = false;
                        repaint();
                    }
                });
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(textColor);
        button.setBorder(new EmptyBorder(12, 24, 12, 24));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    private JTable createEnhancedTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Subtle grid lines
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2d.setColor(BORDER_COLOR);
                
                // Draw horizontal lines
                for (int i = 1; i < getRowCount(); i++) {
                    int y = i * getRowHeight();
                    g2d.drawLine(0, y, getWidth(), y);
                }
                
                g2d.dispose();
            }
        };
        
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(99, 102, 241, 30));
        table.setSelectionForeground(TEXT_PRIMARY);
        
        // Enhanced header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(new Color(248, 250, 252));
        header.setBorder(new EmptyBorder(12, 0, 12, 0));
        header.setOpaque(true);
        
        return table;
    }
    
    private void styleEnhancedScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBackground(Color.WHITE);
        
        // Custom scrollbars
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(203, 213, 225);
                this.trackColor = new Color(248, 250, 252);
            }
            
            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }
            
            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }
            
            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
    }
    
    private JPanel createLoadingOverlay() {
        JPanel overlay = new JPanel() {
            private float rotation = 0f;
            private Timer rotationTimer;
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (isLoading) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    // Semi-transparent background
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                    g2d.setColor(Color.WHITE);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                    
                    // Loading spinner
                    int centerX = getWidth() / 2;
                    int centerY = getHeight() / 2;
                    int radius = 30;
                    
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                    g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    
                    for (int i = 0; i < 12; i++) {
                        float alpha = 1f - (i / 12f);
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                        g2d.setColor(PRIMARY_COLOR);
                        
                        double angle = rotation + (i * Math.PI / 6);
                        int x1 = centerX + (int)(Math.cos(angle) * radius * 0.6);
                        int y1 = centerY + (int)(Math.sin(angle) * radius * 0.6);
                        int x2 = centerX + (int)(Math.cos(angle) * radius);
                        int y2 = centerY + (int)(Math.sin(angle) * radius);
                        
                        g2d.drawLine(x1, y1, x2, y2);
                    }
                    
                    g2d.dispose();
                }
            }
            
            {
                rotationTimer = new Timer(100, e -> {
                    if (isLoading) {
                        rotation += Math.PI / 6;
                        if (rotation >= Math.PI * 2) rotation = 0f;
                        repaint();
                    }
                });
                rotationTimer.start();
            }
        };
        overlay.setOpaque(false);
        return overlay;
    }
    
    // Animation Methods
    
    private void startAnimations() {
        // Background animation timer
        backgroundAnimationTimer = new Timer(50, e -> {
            animationFrame++;
            mainContentPanel.repaint();
            repaint();
        });
        backgroundAnimationTimer.start();
    }
    
    private void fadeInCard() {
        if (fadeTimer != null) fadeTimer.stop();
        cardOpacity = 0f;
        fadeTimer = new Timer(30, e -> {
            cardOpacity = Math.min(1f, cardOpacity + 0.05f);
            mainContentPanel.repaint();
            if (cardOpacity >= 1f) fadeTimer.stop();
        });
        fadeTimer.start();
    }
    
    private void showLoading(boolean show) {
        isLoading = show;
        loadingOverlay.setVisible(show);
        if (show) {
            setCursor(new Cursor(Cursor.WAIT_CURSOR));
        } else {
            setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
    }
    
    // Database Operations
    
    private void loadAllBooks() {
        showLoading(true);
        SwingUtilities.invokeLater(() -> {
            try {
                booksTableModel.setRowCount(0);
                Connection conn = DBConnection.getConnection();
                String sql = "SELECT * FROM books WHERE available = 1";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                	Object[] row = {
                		    rs.getInt("id"),
                		    rs.getString("title"),
                		    rs.getString("author"),
                		    rs.getString("isbn"),
                		    rs.getString("category"),
                		    rs.getBoolean("available") ? "Available" : "Borrowed"  
                		};
                    booksTableModel.addRow(row);
                }
                
                rs.close();
                pstmt.close();
                conn.close();
            } catch (SQLException e) {
                showErrorMessage("Error loading books: " + e.getMessage());
            } finally {
                showLoading(false);
            }
        });
    }
    
    private void searchBooks() {
        String searchTerm = searchField.getText().trim();
        String searchType = (String) searchTypeComboBox.getSelectedItem();
        
        if (searchTerm.isEmpty()) {
            loadAllBooks();
            return;
        }
        
        showLoading(true);
        SwingUtilities.invokeLater(() -> {
            try {
                booksTableModel.setRowCount(0);
                Connection conn = DBConnection.getConnection();
                
                String columnName = getColumnName(searchType);
                String sql = "SELECT * FROM books WHERE " + columnName + " LIKE ? AND available = 1";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, "%" + searchTerm + "%");
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                	Object[] row = {
                		    rs.getInt("id"), 
                		    rs.getString("title"),
                		    rs.getString("author"),
                		    rs.getString("isbn"),
                		    rs.getString("category"),
                		    rs.getBoolean("available") ? "Available" : "Borrowed"
                		};
                    booksTableModel.addRow(row);
                }
                
                rs.close();
                pstmt.close();
                conn.close();
            } catch (SQLException e) {
                showErrorMessage("Error searching books: " + e.getMessage());
            } finally {
                showLoading(false);
            }
        });
    }
    
    private String getColumnName(String searchType) {
        switch (searchType) {
            case "Title": return "title";
            case "Author": return "author";
            case "Category": return "category";
            case "ISBN": return "isbn";
            default: return "title";
        }
    }
    
    private void borrowBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            showErrorMessage("Please select a book to borrow.");
            return;
        }
        
        int bookId = (Integer) booksTableModel.getValueAt(selectedRow, 0);
        String bookTitle = (String) booksTableModel.getValueAt(selectedRow, 1);
        
        showLoading(true);
        SwingUtilities.invokeLater(() -> {
            try {
                Connection conn = DBConnection.getConnection();
                
                // Check if book is still available
                String checkSql = "SELECT available FROM books WHERE id = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setInt(1, bookId);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getBoolean("available")) {
                    // Insert loan record
                	String insertLoanSql = "INSERT INTO loans (user_id, book_id, issue_date, due_date, returned) VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 14 DAY), FALSE)";
                    PreparedStatement insertLoanStmt = conn.prepareStatement(insertLoanSql);
                    insertLoanStmt.setInt(1, currentUser.getId());
                    insertLoanStmt.setInt(2, bookId);
                    insertLoanStmt.executeUpdate();
                    
                    // Update book availability
                    String updateBookSql = "UPDATE books SET available = 0 WHERE id = ?";
                    PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql);
                    updateBookStmt.setInt(1, bookId);
                    updateBookStmt.executeUpdate();
                    
                    showSuccessMessage("Book '" + bookTitle + "' borrowed successfully!");
                    loadAllBooks(); // Refresh the table
                    
                    updateBookStmt.close();
                    insertLoanStmt.close();
                } else {
                    showErrorMessage("This book is no longer available.");
                }
                
                rs.close();
                checkStmt.close();
                conn.close();
            } catch (SQLException e) {
                showErrorMessage("Error borrowing book: " + e.getMessage());
            } finally {
                showLoading(false);
            }
        });
    }
    
    private void loadBorrowedBooks() {
        showLoading(true);
        SwingUtilities.invokeLater(() -> {
            try {
                myBooksTableModel.setRowCount(0);
                Connection conn = DBConnection.getConnection();
                String sql = "SELECT l.id as loan_id, b.title, l.issue_date, l.due_date, " +
                        "IF(l.returned, 'Returned', IF(l.due_date < CURDATE(), 'Overdue', 'Active')) as status " +
                        "FROM loans l JOIN books b ON l.book_id = b.id " +
                        "WHERE l.user_id = ? AND l.returned = FALSE";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, currentUser.getId());
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    Object[] row = {
                        rs.getInt("loan_id"),
                        rs.getString("title"),
                        rs.getDate("issue_date"),
                        rs.getDate("due_date"),
                        rs.getString("status")
                    };
                    myBooksTableModel.addRow(row);
                }
                
                rs.close();
                pstmt.close();
                conn.close();
            } catch (SQLException e) {
                showErrorMessage("Error loading borrowed books: " + e.getMessage());
            } finally {
                showLoading(false);
            }
        });
    }
    
    private void returnBook() {
        int selectedRow = myBooksTable.getSelectedRow();
        if (selectedRow == -1) {
            showErrorMessage("Please select a book to return.");
            return;
        }
        
        int loanId = (Integer) myBooksTableModel.getValueAt(selectedRow, 0);
        String bookTitle = (String) myBooksTableModel.getValueAt(selectedRow, 1);
        
        showLoading(true);
        SwingUtilities.invokeLater(() -> {
            try {
                Connection conn = DBConnection.getConnection();
                
                // Get book ID from loan
                String getBookIdSql = "SELECT book_id FROM loans WHERE id = ?";
                PreparedStatement getBookIdStmt = conn.prepareStatement(getBookIdSql);
                getBookIdStmt.setInt(1, loanId);
                ResultSet rs = getBookIdStmt.executeQuery();
                
                if (rs.next()) {
                    int bookId = rs.getInt("book_id");
                    
                    // Update loan status
                    String updateLoanSql = "UPDATE loans SET returned = TRUE, return_date = CURDATE() WHERE id = ?"; 
                    PreparedStatement updateLoanStmt = conn.prepareStatement(updateLoanSql);
                    updateLoanStmt.setInt(1, loanId);
                    updateLoanStmt.executeUpdate();
                    
                    // Update book availability
                    String updateBookSql = "UPDATE books SET available = 1 WHERE id = ?";
                    PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql);
                    updateBookStmt.setInt(1, bookId);
                    updateBookStmt.executeUpdate();
                    
                    showSuccessMessage("Book '" + bookTitle + "' returned successfully!");
                    loadBorrowedBooks(); // Refresh the table
                    
                    updateBookStmt.close();
                    updateLoanStmt.close();
                }
                
                rs.close();
                getBookIdStmt.close();
                conn.close();
            } catch (SQLException e) {
                showErrorMessage("Error returning book: " + e.getMessage());
            } finally {
                showLoading(false);
            }
        });
    }
    
    private void updateProfile() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        
        if (name.isEmpty() || email.isEmpty()) {
            showErrorMessage("Name and email are required.");
            return;
        }
        
        if (!isValidEmail(email)) {
            showErrorMessage("Please enter a valid email address.");
            return;
        }
        
        showLoading(true);
        SwingUtilities.invokeLater(() -> {
            try {
                Connection conn = DBConnection.getConnection();
                String sql;
                PreparedStatement pstmt;
                
                if (!password.isEmpty()) {
                    // Update with password
                    sql = "UPDATE users SET name = ?, email = ?, password = ? WHERE user_id = ?";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, name);
                    pstmt.setString(2, email);
                    pstmt.setString(3, password);
                    pstmt.setInt(4, currentUser.getId());
                } else {
                    // Update without password
                    sql = "UPDATE users SET name = ?, email = ? WHERE user_id = ?";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, name);
                    pstmt.setString(2, email);
                    pstmt.setInt(3, currentUser.getId());
                }
                
                int rowsAffected = pstmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    // Update current user object
                    currentUser.setName(name);
                    currentUser.setEmail(email);
                    
                    // Clear password field
                    passwordField.setText("");
                    
                    showSuccessMessage("Profile updated successfully!");
                    
                    // Update welcome label in header
                    repaint();
                } else {
                    showErrorMessage("Failed to update profile.");
                }
                
                pstmt.close();
                conn.close();
            } catch (SQLException e) {
                showErrorMessage("Error updating profile: " + e.getMessage());
            } finally {
                showLoading(false);
            }
        });
    }
    
    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }
    
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            // Stop all timers
            if (backgroundAnimationTimer != null) backgroundAnimationTimer.stop();
            if (fadeTimer != null) fadeTimer.stop();
            for (Timer timer : navHoverTimers) {
                if (timer != null) timer.stop();
            }
            
            // Show login window
            SwingUtilities.invokeLater(() -> {
                new LoginPage().setVisible(true);
                dispose();
            });
        }
    }
    
    // Message display methods with enhanced styling
    
    private void showSuccessMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            JDialog dialog = createStyledMessageDialog("Success", message, SUCCESS_COLOR);
            dialog.setVisible(true);
            
            // Auto-close after 3 seconds
            Timer autoCloseTimer = new Timer(3000, e -> dialog.dispose());
            autoCloseTimer.setRepeats(false);
            autoCloseTimer.start();
        });
    }
    
    private void showErrorMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            JDialog dialog = createStyledMessageDialog("Error", message, DANGER_COLOR);
            dialog.setVisible(true);
        });
    }
    
    private JDialog createStyledMessageDialog(String title, String message, Color accentColor) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setUndecorated(true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, 400, 200, 16, 16));
        
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                
                // Accent border
                g2d.setColor(accentColor);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
                
                g2d.dispose();
            }
        };
        mainPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel(title.equals("Success") ? "✓" : "⚠");
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        iconLabel.setForeground(accentColor);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(new EmptyBorder(0, 12, 0, 0));
        
        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);
        
        // Message
        JLabel messageLabel = new JLabel("<html><div style='width: 300px; text-align: center;'>" + message + "</div></html>");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageLabel.setForeground(TEXT_SECONDARY);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Button
        JButton okButton = createEnhancedButton("OK", accentColor, Color.WHITE);
        okButton.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(messageLabel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        
        // Close on Escape key
        dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        return dialog;
    }
    
    // Cleanup method
    @Override
    public void dispose() {
        // Stop all timers to prevent memory leaks
        if (backgroundAnimationTimer != null) backgroundAnimationTimer.stop();
        if (fadeTimer != null) fadeTimer.stop();
        for (Timer timer : navHoverTimers) {
            if (timer != null) timer.stop();
        }
        super.dispose();
    }
}