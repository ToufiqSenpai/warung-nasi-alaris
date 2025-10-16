package com.pbo.tugasbesar.ui.components;

import javax.swing.*;

public class CurrencyField extends CustomInputField {
    private CurrencyTextField currencyTextField;

    @Override
    protected JComponent createInputComponent() {
        currencyTextField = new CurrencyTextField();
        return currencyTextField;
    }

    @Override
    protected void setPlaceholder() {
        currencyTextField.setText(placeholderText);
        currencyTextField.setForeground(PLACEHOLDER_COLOR);
    }

    @Override
    protected String getInputText() {
        return currencyTextField.getText();
    }

    @Override
    protected void setInputText(String text) {
        if (text == null || text.isEmpty()) {
            setPlaceholder();
        } else {
            currencyTextField.setText(text);
            currencyTextField.setForeground(NORMAL_TEXT);
        }
    }

    @Override
    protected boolean isInputEmpty() {
        return getInputText().isEmpty() || getInputText().equals(placeholderText);
    }

    @Override
    protected void onFocusGained() {
        if (currencyTextField.getText().equals(placeholderText)) {
            currencyTextField.setText("");
            currencyTextField.setForeground(NORMAL_TEXT);
        }
    }

    @Override
    protected void onFocusLost() {
        if (currencyTextField.getText().isEmpty()) {
            setPlaceholder();
        }
    }

    public CurrencyTextField getTextField() {
        return currencyTextField;
    }
}
