package com.pbo.tugasbesar.ui.components;

import lombok.Setter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public abstract class CustomInputField extends JPanel {
    protected JLabel label;
    protected JComponent inputComponent;
    protected JLabel errorLabel;
    protected String labelText = "";
    protected String placeholderText = "";
    protected boolean isRequired = false;
    protected boolean hasError;

    // Colors
    protected static final Color NORMAL_BORDER = new Color(200, 200, 200);
    protected static final Color FOCUS_BORDER = new Color(0, 120, 215);
    protected static final Color ERROR_BORDER = new Color(220, 53, 69);
    protected static final Color ERROR_TEXT = new Color(220, 53, 69);
    protected static final Color PLACEHOLDER_COLOR = new Color(150, 150, 150);
    protected static final Color NORMAL_TEXT = Color.BLACK;

    public CustomInputField() {
        this.hasError = false;

        initializeComponents();
        setupLayout();
        setupEvents();
    }

    protected void initializeComponents() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // Label
        label = new JLabel();
        updateLabel();
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Input component (akan di-override di subclass)
        inputComponent = createInputComponent();
        inputComponent.setFont(new Font("Arial", Font.PLAIN, 14));
        inputComponent.setPreferredSize(new Dimension(300, 40));
        inputComponent.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        inputComponent.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Set border
        updateBorder();

        // Set placeholder
        setPlaceholder();

        // Error label
        errorLabel = new JLabel(" "); // Space to maintain height
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        errorLabel.setForeground(ERROR_TEXT);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    protected abstract JComponent createInputComponent();
    protected abstract void setPlaceholder();
    protected abstract String getInputText();
    protected abstract void setInputText(String text);
    protected abstract boolean isInputEmpty();

    protected void setupLayout() {
        add(Box.createVerticalStrut(5));
        add(label);
        add(Box.createVerticalStrut(5));
        add(inputComponent);
        add(Box.createVerticalStrut(3));
        add(errorLabel);
    }

    protected void setupEvents() {
        inputComponent.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                onFocusGained();
                updateBorder();
            }

            @Override
            public void focusLost(FocusEvent e) {
                onFocusLost();
                updateBorder();
            }
        });
    }

    protected abstract void onFocusGained();
    protected abstract void onFocusLost();

    // Custom setters that update components
    public void setLabelText(String labelText) {
        this.labelText = labelText;
        updateLabel();
    }

    public void setPlaceholderText(String placeholderText) {
        this.placeholderText = placeholderText;
        if (inputComponent != null) {
            setPlaceholder();
        }
    }

    public void setRequired(boolean required) {
        this.isRequired = required;
        updateLabel();
        updateBorder();
    }

    protected void updateLabel() {
        String displayText = labelText;
        if (isRequired) {
            displayText += " *";
        }
        label.setText(displayText);

        if (isRequired) {
            // Make the asterisk red
            label.setText("<html>" + labelText + " <font color='red'>*</font></html>");
        }
    }

    protected void updateBorder() {
        Color borderColor;
        if (hasError) {
            borderColor = ERROR_BORDER;
        } else if (inputComponent.hasFocus()) {
            borderColor = FOCUS_BORDER;
        } else {
            borderColor = NORMAL_BORDER;
        }

        inputComponent.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    // Public methods
    public void setErrorText(String errorText) {
        if (errorText != null && !errorText.isEmpty()) {
            errorLabel.setText(errorText);
            hasError = true;
        } else {
            errorLabel.setText(" ");
            hasError = false;
        }
        updateBorder();
    }

    public void clearError() {
        setErrorText(null);
    }

    public String getText() {
        return getInputText();
    }

    public void setText(String text) {
        setInputText(text);
    }

    public boolean isEmpty() {
        return isInputEmpty();
    }

    public JComponent getInputComponent() {
        return inputComponent;
    }

    public boolean hasError() {
        return hasError;
    }
}