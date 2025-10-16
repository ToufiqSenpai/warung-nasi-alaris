package com.pbo.tugasbesar.ui.dialogs;

import java.util.Map;

public class EditMenuFormDialog extends MenuFormDialog implements EditableForm {
    @Override
    public void setVisible(boolean visible, Map<String, Object> data) {
        String price = (String) data.get("Price");

        nameField.setText((String) data.get("Name"));
        categoryComboBox.getComboBox().setSelectedItem(data.get("Category"));
        priceField.getTextField().setCurrencyValue(Long.parseLong(price.replace("Rp ", "").replace(".", "")));
        stockField.setText(data.get("Stock").toString());
        availabilityCheckBox.setSelected((Boolean) data.get("Available"));

        super.setVisible(visible);
    }
}
