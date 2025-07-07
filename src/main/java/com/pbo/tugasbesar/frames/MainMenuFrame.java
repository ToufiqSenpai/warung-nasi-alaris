package com.pbo.tugasbesar.frames;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Objects;

public class MainMenuFrame extends JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainMenuFrame.class.getName());

    public MainMenuFrame() {
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(800, 600);

        // Menu bar setup
        ImageIcon userIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/icons/user.png")));
        JMenuBar menuBar = new JMenuBar();
        JLabel usernameLabel = new JLabel("Username");
        JMenu profileMenu = new JMenu();

        usernameLabel.setBorder(new EmptyBorder(0, 0, 0, 8));
        profileMenu.setIcon(new ImageIcon(userIcon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));

        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(usernameLabel);
        menuBar.add(profileMenu);

        setJMenuBar(menuBar);

        // Main content panel
        ImageIcon transactionIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/icons/transaction.png")));
        JToolBar toolBar = new JToolBar();
        JButton transactionButton = new JButton("Transaction");

        transactionButton.setVerticalTextPosition(SwingConstants.BOTTOM);
        transactionButton.setHorizontalTextPosition(SwingConstants.CENTER);
        transactionButton.setIcon(new ImageIcon(transactionIcon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH)));

        toolBar.add(transactionButton);

        add(toolBar, BorderLayout.NORTH);
    }
}
