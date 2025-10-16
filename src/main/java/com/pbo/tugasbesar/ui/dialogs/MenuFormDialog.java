package com.pbo.tugasbesar.ui.dialogs;

import com.pbo.tugasbesar.enums.MenuCategory;
import com.pbo.tugasbesar.ui.components.ComboBox;
import com.pbo.tugasbesar.ui.components.CurrencyField;
import com.pbo.tugasbesar.ui.components.TextField;

import javax.swing.*;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;
import java.awt.*;

public class MenuFormDialog extends FormDialog{
    protected JPanel mainPanel;
    protected TextField nameField;
    protected ComboBox categoryComboBox;
    protected CurrencyField priceField;
    protected TextField stockField;
    protected JCheckBox availabilityCheckBox;

    public MenuFormDialog() {
        setSize(getWidth(), 500);
    }

    @Override
    public JPanel getMainPanel() {
        if (mainPanel == null) {
            mainPanel = new JPanel(new GridLayout(3, 1, 5, 10));
            mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

            nameField = new TextField();
            categoryComboBox = new ComboBox(getMenuCategoryNames());
            priceField = new CurrencyField();
            stockField = new TextField();
            availabilityCheckBox = new JCheckBox("Available");

            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            mainPanel.add(nameField);
            mainPanel.add(categoryComboBox);
            mainPanel.add(priceField);
            mainPanel.add(stockField);
            mainPanel.add(availabilityCheckBox);

            nameField.setLabelText("Name");
            nameField.setRequired(true);

            categoryComboBox.setLabelText("Category");
            categoryComboBox.setRequired(true);

            priceField.setLabelText("Price");
            priceField.setRequired(true);

            stockField.setLabelText("Stock");
            stockField.setRequired(true);
            stockField.getTextField().setDocument(new PlainDocument() {
                @Override
                public void insertString(int offset, String str, AttributeSet attr) throws BadLocationException {
                    if (str == null) return;

                    String newValue = getText(0, getLength()).substring(0, offset) + str + getText(0, getLength()).substring(offset);

                    if (isValidInteger(newValue)) {
                        super.insertString(offset, str, attr);
                    }
                }

                private boolean isValidInteger(String text) {
                    if (text.isEmpty() || text.equals("-")) return true;
                    try {
                        Integer.parseInt(text);
                        return true;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                }
            });
        }

        return mainPanel;
    }

    public TextField getNameField() {
        return nameField;
    }

    public ComboBox getCategoryComboBox() {
        return categoryComboBox;
    }

    public CurrencyField getPriceField() {
        return priceField;
    }

    public TextField getStockField() {
        return stockField;
    }

    public JCheckBox getAvailabilityCheckBox() {
        return availabilityCheckBox;
    }

    private String[] getMenuCategoryNames() {
        Class<MenuCategory> menuCategoryEnum = MenuCategory.class;
        MenuCategory[] menuCategories = menuCategoryEnum.getEnumConstants();

        return java.util.Arrays.stream(menuCategories)
                .map(MenuCategory::name)
                .toArray(String[]::new);
    }

    @Override
    public void dispose() {
        super.dispose();

        nameField.setText("");
        categoryComboBox.getComboBox().setSelectedIndex(0);
        priceField.getTextField().setCurrencyValue(0);
        stockField.setText("");
        availabilityCheckBox.setSelected(false);
    }
}
