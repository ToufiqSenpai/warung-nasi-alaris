package com.pbo.tugasbesar.ui.dialogs;

import javax.swing.*;
import java.awt.*;

public abstract class FormDialog extends JDialog {
    private final JPanel containerPanel;
    private final JPanel actionButtonPanel;
    protected JButton saveButton;
    protected JButton cancelButton;

    protected FormDialog() {
        containerPanel = new JPanel(new BorderLayout());
        actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");

        containerPanel.add(getMainPanel(), BorderLayout.NORTH);
        containerPanel.add(actionButtonPanel, BorderLayout.SOUTH);

        actionButtonPanel.add(saveButton);
        actionButtonPanel.add(cancelButton);

        cancelButton.addActionListener(e -> dispose());

        setContentPane(containerPanel);
        setSize(600, 400);
        setModal(true);
    }

    public abstract JPanel getMainPanel();

    public void onSaveButtonClick(Runnable action) {
        saveButton.addActionListener(e -> {
            action.run();
        });
    }

    public void onCancelButtonClick(Runnable action) {
        cancelButton.addActionListener(e -> {
            action.run();
        });
    }
}
