package com.pbo.tugasbesar.ui.components;

import javax.swing.*;
import java.awt.*;

public class ComboBox extends CustomInputField {
    private JComboBox<String> comboBox;
    private String[] items;
    private boolean hasPlaceholder = true;

    public ComboBox(String[] items) {
        this.items = items;
        // Set items after parent initialization is complete
        initializeComboBoxItems();
    }

    @Override
    protected JComponent createInputComponent() {
        // Create empty combobox first (will be populated later)
        comboBox = new JComboBox<>();
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (index == 0 && value != null && value.equals(placeholderText)) {
                    setForeground(PLACEHOLDER_COLOR);
                }
                return this;
            }
        });

        // Handle selection changes
        comboBox.addActionListener(e -> {
            hasPlaceholder = comboBox.getSelectedIndex() == 0;
            if (hasPlaceholder) {
                comboBox.setForeground(PLACEHOLDER_COLOR);
            } else {
                comboBox.setForeground(NORMAL_TEXT);
            }
        });

        return comboBox;
    }

    private void initializeComboBoxItems() {
        if (items != null) {
            // Create items array with placeholder
            String[] itemsWithPlaceholder = new String[items.length + 1];
            itemsWithPlaceholder[0] = placeholderText;
            System.arraycopy(items, 0, itemsWithPlaceholder, 1, items.length);

            comboBox.setModel(new DefaultComboBoxModel<>(itemsWithPlaceholder));
            setPlaceholder();
        }
    }

    @Override
    protected void setPlaceholder() {
        if (comboBox != null && comboBox.getItemCount() > 0) {
            comboBox.setSelectedIndex(0);
            comboBox.setForeground(PLACEHOLDER_COLOR);
            hasPlaceholder = true;
        }
    }

    @Override
    protected String getInputText() {
        if (hasPlaceholder) {
            return "";
        }
        return (String) comboBox.getSelectedItem();
    }

    @Override
    protected void setInputText(String text) {
        if (text == null || text.isEmpty()) {
            setPlaceholder();
        } else {
            comboBox.setSelectedItem(text);
            comboBox.setForeground(NORMAL_TEXT);
            hasPlaceholder = false;
        }
    }

    @Override
    protected boolean isInputEmpty() {
        return hasPlaceholder;
    }

    @Override
    protected void onFocusGained() {
        // ComboBox doesn't need special focus handling for placeholder
    }

    @Override
    protected void onFocusLost() {
        // ComboBox doesn't need special focus handling for placeholder
    }

    public JComboBox<String> getComboBox() {
        return comboBox;
    }

    public void setItems(String[] items) {
        this.items = items;
        String[] itemsWithPlaceholder = new String[items.length + 1];
        itemsWithPlaceholder[0] = placeholderText;
        System.arraycopy(items, 0, itemsWithPlaceholder, 1, items.length);

        comboBox.setModel(new DefaultComboBoxModel<>(itemsWithPlaceholder));
        setPlaceholder();
    }
}

