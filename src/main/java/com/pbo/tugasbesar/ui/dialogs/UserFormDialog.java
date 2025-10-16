package com.pbo.tugasbesar.ui.dialogs;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

import com.pbo.tugasbesar.enums.UserRole;
import com.pbo.tugasbesar.ui.components.ComboBox;
import com.pbo.tugasbesar.ui.components.PasswordField;
import com.pbo.tugasbesar.ui.components.TextField;

public class UserFormDialog extends FormDialog {
    protected JPanel mainPanel;
    protected TextField usernameField;
    protected PasswordField passwordField;
    protected ComboBox roleComboBox;

    @Override
    public JPanel getMainPanel() {
        if (mainPanel == null) {
            mainPanel = new JPanel(new GridLayout(3, 1, 5, 10));

            usernameField = new TextField();
            passwordField = new PasswordField();
            roleComboBox = new ComboBox(getUserRoleNames());

            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            mainPanel.add(usernameField);
            mainPanel.add(passwordField);
            mainPanel.add(roleComboBox);

            usernameField.setLabelText("Username");
            usernameField.setRequired(true);

            passwordField.setLabelText("Password");
            passwordField.setRequired(true);

            roleComboBox.setLabelText("Role");
            roleComboBox.setRequired(true);
        }

        return mainPanel;
    }

    public TextField getUsernameField() {
        return usernameField;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }

    public ComboBox getRoleComboBox() {
        return roleComboBox;
    }

    private String[] getUserRoleNames() {
        Class<UserRole> userRoleClass = UserRole.class;
        UserRole[] userRoleConstants = userRoleClass.getEnumConstants();
        return Arrays.stream(userRoleConstants)
                .map(e -> e.name())
                .toArray(String[]::new);
    }

    @Override
    public void dispose() {
        super.dispose();

        usernameField.setText("");
        passwordField.setText("");
        roleComboBox.getComboBox().setSelectedIndex(0);

        usernameField.setErrorText(null);
        passwordField.setErrorText(null);
        roleComboBox.setErrorText(null);
    }
}
