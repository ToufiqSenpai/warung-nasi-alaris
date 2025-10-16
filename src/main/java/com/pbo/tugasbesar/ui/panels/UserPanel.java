package com.pbo.tugasbesar.ui.panels;

import com.pbo.tugasbesar.dtos.user.CreateUserDto;
import com.pbo.tugasbesar.dtos.user.UpdateUserDto;
import com.pbo.tugasbesar.dtos.user.UserDto;
import com.pbo.tugasbesar.helpers.ConstraintViolationHelper;
import com.pbo.tugasbesar.services.UserService;
import com.pbo.tugasbesar.ui.components.ComboBox;
import com.pbo.tugasbesar.ui.components.CustomTable;
import com.pbo.tugasbesar.ui.components.PasswordField;
import com.pbo.tugasbesar.ui.components.TextField;
import com.pbo.tugasbesar.ui.dialogs.EditUserFormDialog;
import com.pbo.tugasbesar.ui.dialogs.ErrorDialog;
import com.pbo.tugasbesar.ui.dialogs.UserFormDialog;
import com.pbo.tugasbesar.ui.dialogs.WarningDialog;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@Component
@Slf4j
public class UserPanel extends JPanel {
    private JLabel titleLabel;
    private JPanel titlePanel;
    private JButton addUserButton;
//    private JPanel addUserButtonPanel; // Not used, can be removed
    private TextField searchField;
    private JPanel searchPanel;
    private JPanel tablePanel;
    private JPanel topTablePanel;
    private UserFormDialog addUserDialog;
    private DefaultTableModel tableModel;
    private CustomTable<EditUserFormDialog> userTable;
    private EditUserFormDialog editUserFormDialog;
    private WarningDialog deleteUserDialog;

    private Timer searchTimer;
    private static final int SEARCH_DELAY = 300; // milliseconds
    private List<UserDto> cachedUsers = new ArrayList<>();
    private boolean dataLoaded = false;

    // Inject
    private final UserService userService;

    public UserPanel(UserService userService) {
        this.userService = userService;

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        String[] columnNames = {"ID", "Username", "Role", "Created At", "Updated At"};
        titleLabel = new JLabel("USER MANAGEMENT");
        titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        addUserButton = new JButton("Add User");
//        addUserButtonPanel = new JPanel(new BorderLayout());
        searchField = new TextField();
        searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tablePanel = new JPanel(new BorderLayout());
        topTablePanel = new JPanel(new BorderLayout());
        addUserDialog = new UserFormDialog();
        editUserFormDialog = new EditUserFormDialog();
        deleteUserDialog = new WarningDialog();
        tableModel = new DefaultTableModel(columnNames, 0);
        userTable = new CustomTable<>(editUserFormDialog, deleteUserDialog);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
        titlePanel.add(titleLabel);

        Dimension buttonSize = new Dimension(100, 30);
        addUserButton.setPreferredSize(buttonSize);
        addUserButton.setMaximumSize(buttonSize);
        addUserButton.setMinimumSize(buttonSize);
        addUserButton.addActionListener(this::onAddUserButtonClick);

        searchTimer = new Timer(SEARCH_DELAY, e -> filterUserData(searchField.getText()));
        searchTimer.setRepeats(false);
        searchField.setLabelText("Search by Username");
        searchField.setPlaceholderText("Enter username to search...");
        searchField.getTextField().setSize(searchField.getTextField().getWidth(), 20);
        searchField.getTextField().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterUserData(searchField.getText());
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterUserData(searchField.getText());
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterUserData(searchField.getText());
            }
        });

        searchPanel.add(searchField);

        topTablePanel.setLayout(new BoxLayout(topTablePanel, BoxLayout.X_AXIS));
        topTablePanel.add(searchPanel, BorderLayout.WEST);
        topTablePanel.add(Box.createHorizontalGlue());
        topTablePanel.add(addUserButton, BorderLayout.EAST);

        addUserDialog.setTitle("Add User");
        addUserDialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        addUserDialog.onSaveButtonClick(this::onAddUserDialogSave);
        addUserDialog.onCancelButtonClick(this::onAddUserDialogCancel);

        deleteUserDialog.setTitle("Delete User");
        deleteUserDialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        deleteUserDialog.onYesButtonClick(this::onDeleteUserDialogYesButtonClick);
        deleteUserDialog.onNoButtonClick(this::onDeleteUserDialogNoButtonClick);

        editUserFormDialog.setTitle("Edit User");
        editUserFormDialog.onSaveButtonClick(this::onEditUserSave);
        editUserFormDialog.onCancelButtonClick(this::onEditUserCancel);

        userTable.setModel(tableModel);
        userTable.setFillsViewportHeight(true);
        userTable.getColumnModel().getColumn(0).setPreferredWidth(30);  // ID
        userTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Username
        userTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Role
        userTable.getColumnModel().getColumn(3).setPreferredWidth(150); // Created At
        userTable.getColumnModel().getColumn(4).setPreferredWidth(150); // Updated At
        userTable.setPreferredScrollableViewportSize(new Dimension(userTable.getPreferredSize().width, 400));
        userTable.setDynamicDeleteMessage(row -> "Are you sure you want to delete user with username: " + row.get("Username") + "?");

        tablePanel.setBorder(BorderFactory.createEmptyBorder(80, 80, 80, 80));
        tablePanel.add(topTablePanel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        add(titlePanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        loadUserData();
    }

    private void filterUserData(String searchText) {
        tableModel.setRowCount(0);

        if (searchText.trim().isEmpty()) {
            loadUserData(); // This will use cached data
            return;
        }

        String searchLower = searchText.toLowerCase().trim();

        // Filter from cached data instead of calling service
        Object[][] filteredData = cachedUsers.stream()
                .filter(user -> user.getUsername().toLowerCase().contains(searchLower))
                .map(this::mapUserToTableRow)
                .toArray(Object[][]::new);

        for (Object[] row : filteredData) {
            tableModel.addRow(row);
        }
    }

    private void loadUserData() {
        // Load data from service only once or when cache is invalidated
        if (!dataLoaded) {
            cachedUsers = userService.getAllUsers();
            dataLoaded = true;
        }

        tableModel.setRowCount(0);
        Object[][] data = cachedUsers.stream()
                .map(this::mapUserToTableRow)
                .toArray(Object[][]::new);

        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }

    private Object[] mapUserToTableRow(UserDto user) {
        return new Object[]{
                user.getId(),
                user.getUsername(),
                user.getRole().name(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        };
    }

    private void onAddUserButtonClick(ActionEvent e) {
        addUserDialog.setVisible(true);
    }

    private void onAddUserDialogSave() {
        TextField usernameField = addUserDialog.getUsernameField();
        PasswordField passwordField = addUserDialog.getPasswordField();
        ComboBox role = addUserDialog.getRoleComboBox();
        CreateUserDto dto = new CreateUserDto(usernameField.getText(), passwordField.getText(), ((String)role.getComboBox().getSelectedItem()).toUpperCase());

        try {
            UserDto user = userService.createUser(dto);

            // Add to cache and table
            cachedUsers.add(user);
            Object[] newRow = mapUserToTableRow(user);
            tableModel.addRow(newRow);

            addUserDialog.dispose();
        } catch(ConstraintViolationException exception) {
            usernameField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("username", exception.getConstraintViolations()));
            passwordField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("password", exception.getConstraintViolations()));
            role.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("role", exception.getConstraintViolations()));
        }
    }

    private void onAddUserDialogCancel() {
        addUserDialog.setVisible(false);
    }

    private void onEditUserSave() {
        TextField usernameField = editUserFormDialog.getUsernameField();
        PasswordField passwordField = editUserFormDialog.getPasswordField();
        ComboBox roleComboBox = editUserFormDialog.getRoleComboBox();

        int rowIndex = userTable.getSelectedRow();
        Map<String, Object> selectedRow = userTable.getSelectedRowData();

        if (selectedRow != null) {
            try {
                String userId = (String) selectedRow.get("ID");
                String username = usernameField.getText();
                String password = passwordField.getText();
                String role = (String) roleComboBox.getComboBox().getSelectedItem();
                UpdateUserDto updateUserDto = new UpdateUserDto(
                        username.isBlank() ? null : username,
                        password.isBlank() ? null : password,
                        role == null ? null : role.toUpperCase()
                );

                UserDto updatedUser = userService.updateUserById(userId, updateUserDto);

                // Update cache
                cachedUsers.replaceAll(user -> user.getId().equals(userId) ? updatedUser : user);

                // Update the table model
                tableModel.setValueAt(updatedUser.getUsername(), rowIndex, 1);
                tableModel.setValueAt(updatedUser.getRole().name(), rowIndex, 2);
                tableModel.setValueAt(updatedUser.getCreatedAt(), rowIndex, 3);
                tableModel.setValueAt(updatedUser.getUpdatedAt(), rowIndex, 4);

                editUserFormDialog.dispose();
            } catch (ConstraintViolationException exception) {
                usernameField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("username", exception.getConstraintViolations()));
                passwordField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("password", exception.getConstraintViolations()));
                roleComboBox.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("role", exception.getConstraintViolations()));
            }
        }
    }

    private void onEditUserCancel() {
        editUserFormDialog.setVisible(false);
    }

    private void onDeleteUserDialogYesButtonClick() {
        int rowIndex = userTable.getSelectedRow();
        Map<String, Object> selectedRow = userTable.getSelectedRowData();

        if (selectedRow != null) {
            try {
                String userId = (String) selectedRow.get("ID");
                userService.deleteUser(userId);

                // Remove from cache
                cachedUsers.removeIf(user -> user.getId().equals(userId));

                // Remove the row from the table model
                tableModel.removeRow(rowIndex);

                deleteUserDialog.setVisible(false);
            } catch (IllegalStateException ex) {
                log.error("Failed to delete user", ex);
                new ErrorDialog((Frame) SwingUtilities.getWindowAncestor(this), "Runtime Error", "Failed to delete user", ex).setVisible(true);
            }
        }

        deleteUserDialog.dispose();
    }

    private void onDeleteUserDialogNoButtonClick() {
        deleteUserDialog.setVisible(false);
    }
}
