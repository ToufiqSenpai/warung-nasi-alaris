package com.pbo.tugasbesar.ui.frames;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.Objects;

public class LoadingFrame extends JWindow {
    private static final String TITLE = "Pemrograman Berbasis Objek";

    // Colors
    private static final Color BACKGROUND_COLOR = Color.WHITE;
    private static final Color HEADER_COLOR = Color.BLACK;
    private static final Color TEXT_COLOR = Color.WHITE;

    // Components
    private JPanel mainPanel;
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JLabel imageLabel;
    private JLabel logLabel;

    // Mouse drag variables
    private int mouseX, mouseY;

    public LoadingFrame() {
        createComponents();
        layoutComponents();
    }

    private void createComponents() {
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(HEADER_COLOR);
        headerPanel.setPreferredSize(new Dimension(0, 80));

        titleLabel = new JLabel(TITLE);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_COLOR);

        logLabel = new JLabel("Loading, please wait...");
        logLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logLabel.setForeground(Color.BLACK);

        imageLabel = new JLabel();
        try {
            URL imageUrl = getClass().getResource("/images/loading-image.jpg");
            ImageIcon icon = new ImageIcon(Objects.requireNonNull(imageUrl));
            imageLabel.setIcon(icon);
        } catch (Exception e) {
            imageLabel.setText("Image not found");
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    private void layoutComponents() {
        headerPanel.add(titleLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(imageLabel, BorderLayout.CENTER);

        add(mainPanel);
        pack();
        setLocationRelativeTo(null); // Center the frame
    }
}