package com.pbo.tugasbesar.ui.frames;

import com.pbo.tugasbesar.dtos.auth.LoginDto;
import com.pbo.tugasbesar.services.AuthService;
import com.pbo.tugasbesar.ui.components.TextField;
import com.pbo.tugasbesar.ui.components.PasswordField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.Objects;

@Component
@Slf4j
public class LoginFrame extends JFrame {
    private int mouseX, mouseY;

    // Components
    private JPanel mainPanel;
    private JPanel contentPanel;
    private JLabel titleLabel;
    private JLabel logoLabel;
    private TextField usernameField;
    private PasswordField passwordField;
    private JButton loginButton;
    private JLabel closeButton;

    // Dependencies
    private final AuthService authService;
    private final MainFrame mainFrame;

    public LoginFrame(AuthService authService, MainFrame mainFrame) {
        this.authService = authService;
        this.mainFrame = mainFrame;

        initializeFrame();
        initializeComponents();
        setupLayout();
        setupEventListeners();
        pack();
        setLocationRelativeTo(null);
    }

    private void initializeFrame() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
//        setUndecorated(true);
        setLayout(new BorderLayout());
        setSize(800, 600);
    }

    private void initializeComponents() {
        mainPanel = new JPanel(new BorderLayout());
        contentPanel = new JPanel();
        contentPanel.setBackground(Color.WHITE);

        // Title and logo
        titleLabel = new JLabel();
        titleLabel.setIcon(loadScaledIcon("/icons/nama_bg_remove.png", 200, 127));

        logoLabel = new JLabel();
        logoLabel.setIcon(loadScaledIcon("/icons/bibimbap.jpg", 150, 150));

        // Input fields
        usernameField = new TextField();
        usernameField.setOpaque(false);
        usernameField.setLabelText("Username");
        usernameField.setRequired(true);

        passwordField = new PasswordField();
        passwordField.setOpaque(false);
        passwordField.setLabelText("Password");
        passwordField.setRequired(true);

        // Login button
        loginButton = new JButton("LOGIN");
        loginButton.setBackground(new Color(255, 153, 0));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(loginButton.getFont().deriveFont(Font.BOLD, 14f));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setPreferredSize(new Dimension(380, 58));

        // Close button
        closeButton = new JLabel();
//        closeButton.setIcon();
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void setupLayout() {
        contentPanel.setLayout(new BorderLayout());

        // Top panel for close button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(closeButton);

        // Center panel with GridBagLayout for main content
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();

        // Left side - Login form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints formGbc = new GridBagConstraints();

        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formGbc.insets = new Insets(0, 0, 35, 0);
        formGbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(usernameField, formGbc);

        formGbc.gridy = 1;
        formPanel.add(passwordField, formGbc);

        formGbc.gridy = 2;
        formGbc.insets = new Insets(56, 0, 0, 0);
        formPanel.add(loginButton, formGbc);

        // Right side - Logo and title
        JPanel logoPanel = new JPanel(new GridBagLayout());
        logoPanel.setBackground(Color.WHITE);
        GridBagConstraints logoGbc = new GridBagConstraints();

        logoGbc.gridx = 0;
        logoGbc.gridy = 0;
        logoGbc.insets = new Insets(0, 0, 27, 0);
        logoGbc.anchor = GridBagConstraints.CENTER;
        logoPanel.add(titleLabel, logoGbc);

        logoGbc.gridy = 1;
        logoGbc.insets = new Insets(0, 0, 0, 0);
        logoPanel.add(logoLabel, logoGbc);

        // Add form and logo panels to center panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(30, 114, 69, 36);
        gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.add(formPanel, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(30, 0, 69, 30);
        centerPanel.add(logoPanel, gbc);

        // Add panels to main content panel
        contentPanel.add(topPanel, BorderLayout.NORTH);
        contentPanel.add(centerPanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void setupEventListeners() {
        // Window dragging
        contentPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });

        contentPanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int x = e.getXOnScreen();
                int y = e.getYOnScreen();
                setLocation(x - mouseX, y - mouseY);
            }
        });

        // Close button
        closeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
            }
        });

        // Login button
        loginButton.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        LoginDto dto = new LoginDto(username, password);

        boolean isAuthenticated = authService.login(dto);

        if (isAuthenticated) {
            log.info("Login successful for user: {}", username);

            setVisible(false);
            mainFrame.setVisible(true);

            usernameField.setText("");
            passwordField.setText("");
        } else {
            log.warn("Login failed for user: {}", username);
            JOptionPane.showMessageDialog(this, "Invalid username or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ImageIcon loadScaledIcon(String path, int width, int height) {
        try {
            ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource(path)));
            Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        } catch (Exception e) {
            log.error("Could not load icon: {}", path, e);
            return null;
        }
    }
}