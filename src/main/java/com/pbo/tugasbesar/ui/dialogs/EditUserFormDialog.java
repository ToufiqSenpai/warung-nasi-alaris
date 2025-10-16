package com.pbo.tugasbesar.ui.dialogs;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class EditUserFormDialog extends UserFormDialog implements EditableForm {
    @Override
    public void setVisible(boolean visible, Map<String, Object> data) {
        usernameField.setText((String) data.get("Username"));
        roleComboBox.getComboBox().setSelectedItem(data.get("Role"));

        super.setVisible(visible);
    }
}
