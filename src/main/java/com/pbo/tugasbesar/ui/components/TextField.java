package com.pbo.tugasbesar.ui.components;

import javax.swing.*;

// TextField implementation
public class TextField extends CustomInputField {
    private JTextField textField;

    @Override
    protected JComponent createInputComponent() {
        textField = new JTextField();
        return textField;
    }

    @Override
    protected void setPlaceholder() {
        textField.setText(placeholderText);
        textField.setForeground(PLACEHOLDER_COLOR);
    }

    @Override
    protected String getInputText() {
        String text = textField.getText();
        if (text.equals(placeholderText)) {
            return "";
        }
        return text;
    }

    @Override
    protected void setInputText(String text) {
        if (text == null || text.isEmpty()) {
            setPlaceholder();
        } else {
            textField.setText(text);
            textField.setForeground(NORMAL_TEXT);
        }
    }

    @Override
    protected boolean isInputEmpty() {
        return getInputText().isEmpty();
    }

    @Override
    protected void onFocusGained() {
        if (textField.getText().equals(placeholderText)) {
            textField.setText("");
            textField.setForeground(NORMAL_TEXT);
        }
    }

    @Override
    protected void onFocusLost() {
        if (textField.getText().isEmpty()) {
            setPlaceholder();
        }
    }

    public JTextField getTextField() {
        return textField;
    }
}
