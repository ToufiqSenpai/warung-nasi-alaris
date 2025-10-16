package com.pbo.tugasbesar.ui.dialogs;

import javax.swing.*;
import java.awt.*;

public class WarningDialog extends JDialog {
    private final JPanel panel;
    private final JLabel iconLabel;
    private final JLabel messageLabel;
    private final JPanel actionButtonPanel;
    private final JButton yesButton;
    private final JButton noButton;

    public WarningDialog() {
        panel = new JPanel(new BorderLayout());
        iconLabel = new JLabel(UIManager.getIcon("OptionPane.warningIcon"));
        messageLabel = new JLabel("Are you sure you want to proceed?");
        actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        yesButton = new JButton("Yes");
        noButton = new JButton("No");

        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        actionButtonPanel.add(yesButton);
        actionButtonPanel.add(noButton);

        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(messageLabel, BorderLayout.CENTER);
        panel.add(actionButtonPanel, BorderLayout.SOUTH);

        setModal(true);
        setTitle("Warning");
        setContentPane(panel);
        setDefaultCloseOperation(HIDE_ON_CLOSE);
        pack();
    }

    public void setMessage(String message) {
        messageLabel.setText(message);
        pack();
    }

    public void onYesButtonClick(Runnable action) {
        yesButton.addActionListener(e -> {
            action.run();
        });
    }

    public void onNoButtonClick(Runnable action) {
        noButton.addActionListener(e -> {
            action.run();
        });
    }
}
