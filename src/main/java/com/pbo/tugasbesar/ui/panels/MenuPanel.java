package com.pbo.tugasbesar.ui.panels;

import com.pbo.tugasbesar.dtos.menu.CreateMenuDto;
import com.pbo.tugasbesar.dtos.menu.MenuDto;
import com.pbo.tugasbesar.dtos.menu.UpdateMenuDto;
import com.pbo.tugasbesar.helpers.ConstraintViolationHelper;
import com.pbo.tugasbesar.services.MenuService;
import com.pbo.tugasbesar.ui.components.ComboBox;
import com.pbo.tugasbesar.ui.components.CurrencyField;
import com.pbo.tugasbesar.ui.components.CustomTable;
import com.pbo.tugasbesar.ui.components.TextField;
import com.pbo.tugasbesar.ui.dialogs.*;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@Slf4j
public class MenuPanel extends JPanel {
    private JLabel titleLabel;
    private JPanel titlePanel;
    private JButton addMenuButton;
    private TextField searchField;
    private JPanel searchPanel;
    private JPanel tablePanel;
    private JPanel topTablePanel;
    private MenuFormDialog addMenuDialog;
    private DefaultTableModel tableModel;
    private CustomTable<EditMenuFormDialog> menuTable;
    private EditMenuFormDialog editMenuFormDialog;
    private WarningDialog deleteMenuDialog;

    private Timer searchTimer;
    private static final int SEARCH_DELAY = 300; // milliseconds
    private List<MenuDto> cachedMenus = new ArrayList<>();
    private boolean dataLoaded = false;

    // Inject
    private final MenuService menuService;

    public MenuPanel(MenuService menuService) {
        this.menuService = menuService;

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        String[] columnNames = {"ID", "Name", "Category", "Price", "Stock", "Available", "Created At", "Updated At"};
        titleLabel = new JLabel("MENU MANAGEMENT");
        titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        addMenuButton = new JButton("Add Menu");
        searchField = new TextField();
        searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tablePanel = new JPanel(new BorderLayout());
        topTablePanel = new JPanel(new BorderLayout());
        addMenuDialog = new MenuFormDialog();
        editMenuFormDialog = new EditMenuFormDialog();
        deleteMenuDialog = new WarningDialog();
        tableModel = new DefaultTableModel(columnNames, 0);
        menuTable = new CustomTable<>(editMenuFormDialog, deleteMenuDialog);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
        titlePanel.add(titleLabel);

        Dimension buttonSize = new Dimension(100, 30);
        addMenuButton.setPreferredSize(buttonSize);
        addMenuButton.setMaximumSize(buttonSize);
        addMenuButton.setMinimumSize(buttonSize);
        addMenuButton.addActionListener(this::onAddUserButtonClick);

        searchTimer = new Timer(SEARCH_DELAY, e -> filterMenuData(searchField.getText()));
        searchTimer.setRepeats(false);
        searchField.setLabelText("Search by Menu Name");
        searchField.setPlaceholderText("Enter menu name to search...");
        searchField.getTextField().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterMenuData(searchField.getText());
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterMenuData(searchField.getText());
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterMenuData(searchField.getText());
            }
        });

        searchPanel.add(searchField);

        topTablePanel.setLayout(new BoxLayout(topTablePanel, BoxLayout.X_AXIS));
        topTablePanel.add(searchPanel);
        topTablePanel.add(Box.createHorizontalGlue());
        topTablePanel.add(addMenuButton);

        addMenuDialog.setTitle("Add Menu");
        addMenuDialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        addMenuDialog.onCancelButtonClick(this::onAddMenuCancel);
        addMenuDialog.onSaveButtonClick(this::onAddMenuSave);

        deleteMenuDialog.setTitle("Delete Menu");
        deleteMenuDialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        deleteMenuDialog.onYesButtonClick(this::onDeleteUserDialogYesButtonClick);
        deleteMenuDialog.onNoButtonClick(this::onDeleteUserDialogNoButtonClick);

        editMenuFormDialog.setTitle("Edit Menu");
        editMenuFormDialog.onSaveButtonClick(this::onEditMenuSave);
        editMenuFormDialog.onCancelButtonClick(this::onEditUserCancel);

        menuTable.setModel(tableModel);
        menuTable.setFillsViewportHeight(true);
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(30);  // ID
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Name
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(50);  // Category
        menuTable.getColumnModel().getColumn(3).setPreferredWidth(60); // Price
        menuTable.getColumnModel().getColumn(4).setPreferredWidth(30); // Stock
        menuTable.getColumnModel().getColumn(5).setPreferredWidth(30); // Available
        menuTable.setPreferredScrollableViewportSize(new Dimension(menuTable.getPreferredSize().width, 400));
        menuTable.setDynamicDeleteMessage(row -> "Are you sure you want to delete menu " + row.get("Name") + "?");

        tablePanel.setBorder(BorderFactory.createEmptyBorder(80, 80, 80, 80));
        tablePanel.add(topTablePanel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        add(titlePanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        loadMenuData();
    }

    private void filterMenuData(String searchText) {
        tableModel.setRowCount(0);

        if (searchText.trim().isEmpty()) {
            loadMenuData(); // This will use cached data
            return;
        }

        String searchLower = searchText.toLowerCase().trim();

        // Filter from cached data instead of calling service
        Object[][] filteredData = cachedMenus.stream()
                .filter(menu -> menu.getName().toLowerCase().contains(searchLower))
                .map(this::mapMenuToTableRow)
                .toArray(Object[][]::new);

        for (Object[] row : filteredData) {
            tableModel.addRow(row);
        }
    }

    private void loadMenuData() {
        // Load data from service only once or when cache is invalidated
        if (!dataLoaded) {
            cachedMenus = menuService.getAllMenus();
            dataLoaded = true;
        }

        tableModel.setRowCount(0);
        Object[][] data = cachedMenus.stream()
                .map(this::mapMenuToTableRow)
                .toArray(Object[][]::new);

        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }

    private Object[] mapMenuToTableRow(MenuDto menu) {
        return new Object[]{
                menu.getId(),
                menu.getName(),
                menu.getCategory().name(),
                String.format("Rp %s", NumberFormat.getNumberInstance(new Locale("id", "ID")).format(menu.getPrice())),
                menu.getStock(),
                menu.isAvailable(),
                menu.getCreatedAt(),
                menu.getUpdatedAt()
        };
    }

    private void onAddUserButtonClick(ActionEvent e) {
        addMenuDialog.setVisible(true);
    }

    private void onAddMenuSave() {
        TextField nameField = addMenuDialog.getNameField();
        ComboBox categoryComboBox = addMenuDialog.getCategoryComboBox();
        CurrencyField priceField = addMenuDialog.getPriceField();
        TextField stockField = addMenuDialog.getStockField();
        JCheckBox availabilityCheckBox = addMenuDialog.getAvailabilityCheckBox();
        CreateMenuDto dto = new CreateMenuDto(
                nameField.getText(),
                (String) categoryComboBox.getComboBox().getSelectedItem(),
                priceField.getTextField().getCurrencyValue(),
                stockField.getText().isEmpty() ? 0 : Integer.parseInt(stockField.getText()),
                availabilityCheckBox.isSelected()
        );

        try {
            MenuDto menu = menuService.createMenu(dto);

            // Add to cache and table
            cachedMenus.add(menu);
            Object[] newRow = mapMenuToTableRow(menu);
            tableModel.addRow(newRow);

            addMenuDialog.dispose();
        } catch (ConstraintViolationException exception) {
            nameField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("name", exception.getConstraintViolations()));
            categoryComboBox.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("category", exception.getConstraintViolations()));
            priceField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("price", exception.getConstraintViolations()));
            stockField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("stock", exception.getConstraintViolations()));
        }
    }

    private void onAddMenuCancel() {
        addMenuDialog.setVisible(false);
    }

    private void onEditMenuSave() {
        TextField nameField = editMenuFormDialog.getNameField();
        ComboBox categoryComboBox = editMenuFormDialog.getCategoryComboBox();
        CurrencyField priceField = editMenuFormDialog.getPriceField();
        TextField stockField = editMenuFormDialog.getStockField();
        JCheckBox availabilityCheckBox = editMenuFormDialog.getAvailabilityCheckBox();

        int rowIndex = menuTable.getSelectedRow();
        Map<String, Object> selectedRow = menuTable.getSelectedRowData();

        if (selectedRow != null) {
            try {
                String menuId = (String) selectedRow.get("ID");
                String name = nameField.getText();
                String category = (String) categoryComboBox.getComboBox().getSelectedItem();
                long price = priceField.getTextField().getCurrencyValue();
                String stockText = stockField.getText();

                UpdateMenuDto updateMenuDto = new UpdateMenuDto(
                        name.isBlank() ? null : name,
                        category == null ? null : category.toUpperCase(),
                        (double) price,
                        stockText.isEmpty() ? null : Integer.parseInt(stockText),
                        availabilityCheckBox.isSelected()
                );

                MenuDto updatedMenu = menuService.updateMenu(menuId, updateMenuDto);

                // Update cache
                cachedMenus.replaceAll(menu -> menu.getId().equals(menuId) ? updatedMenu : menu);

                // Update the table model
                tableModel.setValueAt(updatedMenu.getName(), rowIndex, 1);
                tableModel.setValueAt(updatedMenu.getCategory().name(), rowIndex, 2);
                tableModel.setValueAt(String.format("Rp %s", NumberFormat.getNumberInstance(new Locale("id", "ID")).format(updatedMenu.getPrice())), rowIndex, 3);
                tableModel.setValueAt(updatedMenu.getStock(), rowIndex, 4);
                tableModel.setValueAt(updatedMenu.isAvailable(), rowIndex, 5);
                tableModel.setValueAt(updatedMenu.getCreatedAt(), rowIndex, 6);
                tableModel.setValueAt(updatedMenu.getUpdatedAt(), rowIndex, 7);

                editMenuFormDialog.dispose();
            } catch (ConstraintViolationException exception) {
                nameField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("name", exception.getConstraintViolations()));
                categoryComboBox.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("category", exception.getConstraintViolations()));
                priceField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("price", exception.getConstraintViolations()));
                stockField.setErrorText(ConstraintViolationHelper.getFirstErrorMessage("stock", exception.getConstraintViolations()));
            }
        }
    }

    private void onEditUserCancel() {
        editMenuFormDialog.setVisible(false);
    }

    private void onDeleteUserDialogYesButtonClick() {
        int rowIndex = menuTable.getSelectedRow();
        Map<String, Object> selectedRow = menuTable.getSelectedRowData();

        if (selectedRow != null) {
            try {
                String menuId = (String) selectedRow.get("ID");
                menuService.deleteMenu(menuId);

                // Remove from cache
                cachedMenus.removeIf(menu -> menu.getId().equals(menuId));

                // Remove the row from the table model
                tableModel.removeRow(rowIndex);

                deleteMenuDialog.setVisible(false);
            } catch (Exception ex) {
                log.error("Failed to delete menu", ex);
                new ErrorDialog((Frame) SwingUtilities.getWindowAncestor(this), "Runtime Error", "Failed to delete menu", ex);
            }
        }

        deleteMenuDialog.dispose();
    }

    private void onDeleteUserDialogNoButtonClick() {
        deleteMenuDialog.setVisible(false);
    }
}