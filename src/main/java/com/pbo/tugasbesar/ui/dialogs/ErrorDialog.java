package com.pbo.tugasbesar.ui.dialogs;

import javax.swing.*;
import java.awt.*;

public class ErrorDialog extends JDialog {
    public ErrorDialog(Frame owner, String title, String message, Throwable ex) {
        super(owner, title, true); // true = modal

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel iconLabel = new JLabel(UIManager.getIcon("OptionPane.errorIcon"));
        panel.add(iconLabel, BorderLayout.WEST);

        JTextArea textArea = new JTextArea(message + "\n\n" + ex.toString());
        textArea.setEditable(false);
        textArea.setBackground(null);
        textArea.setBorder(null);
        textArea.setFocusable(false);
        textArea.getCaret().setVisible(false);

        panel.add(textArea, BorderLayout.CENTER);

        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> {
            dispose();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(okButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(owner);
    }
}
