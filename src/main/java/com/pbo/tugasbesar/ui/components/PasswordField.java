package com.pbo.tugasbesar.ui.components;

import javax.swing.*;

public class PasswordField extends CustomInputField {
    private JPasswordField passwordField;
    private boolean isShowingPlaceholder = true;

    @Override
    protected JComponent createInputComponent() {
        passwordField = new JPasswordField();
        return passwordField;
    }

    @Override
    protected void setPlaceholder() {
        passwordField.setText(placeholderText);
        passwordField.setForeground(PLACEHOLDER_COLOR);
        passwordField.setEchoChar((char) 0); // Show placeholder as plain text
        isShowingPlaceholder = true;
    }

    @Override
    protected String getInputText() {
        if (isShowingPlaceholder) {
            return "";
        }
        return new String(passwordField.getPassword());
    }

    @Override
    protected void setInputText(String text) {
        if (text == null || text.isEmpty()) {
            setPlaceholder();
        } else {
            passwordField.setText(text);
            passwordField.setForeground(NORMAL_TEXT);
            passwordField.setEchoChar('●'); // Set back to password mode
            isShowingPlaceholder = false;
        }
    }

    @Override
    protected boolean isInputEmpty() {
        return getInputText().isEmpty();
    }

    @Override
    protected void onFocusGained() {
        if (isShowingPlaceholder) {
            passwordField.setText("");
            passwordField.setForeground(NORMAL_TEXT);
            passwordField.setEchoChar('●'); // Enable password mode
            isShowingPlaceholder = false;
        }
    }

    @Override
    protected void onFocusLost() {
        if (passwordField.getPassword().length == 0) {
            setPlaceholder();
        }
    }

    public JPasswordField getPasswordField() {
        return passwordField;
    }

    public char[] getPassword() {
        if (isShowingPlaceholder) {
            return new char[0];
        }
        return passwordField.getPassword();
    }
}

