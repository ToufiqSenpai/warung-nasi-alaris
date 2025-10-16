package com.pbo.tugasbesar.ui.panels;

import com.pbo.tugasbesar.dtos.menu.MenuDto;
import com.pbo.tugasbesar.dtos.transaction.CreateTransactionDto;
import com.pbo.tugasbesar.dtos.transaction.CreateTransactionItemDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionDto;
import com.pbo.tugasbesar.services.AuthService;
import com.pbo.tugasbesar.services.MenuService;
import com.pbo.tugasbesar.services.TransactionService;
import com.pbo.tugasbesar.ui.components.CurrencyTextField;
import com.pbo.tugasbesar.ui.dialogs.TransactionDetailDialog;
import jakarta.validation.ConstraintViolationException;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Vector;

@Component
public class OrderPanel extends JPanel {
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> itemComboBox;
    private JSpinner quantitySpinner;
    private JLabel totalLabel;
    private JButton addButton, removeButton, processButton, clearButton;
    private CurrencyTextField paidAmountField;
    private JLabel paidLabel;
    private JLabel changeLabel;
    private JLabel menuStockLabel;

    // Data menu items dengan harga
    private Map<String, MenuDto> menuItems;
    private final DecimalFormat currencyFormat;

    // Dependencies
    private final MenuService menuService;
    private final TransactionService transactionService;
    private final AuthService authService;

    private Font derivedFont;

    public OrderPanel(MenuService menuService, TransactionService transactionService, AuthService authService) {
        this.menuService = menuService;
        this.transactionService = transactionService;
        this.authService = authService;

        currencyFormat = new DecimalFormat("#,###");
        derivedFont = getFont() != null ? getFont().deriveFont(Font.PLAIN, 14f) : new Font("Arial", Font.PLAIN, 14);
        initializeMenuItems();
        initializeComponents();
        layoutComponents();
        addEventListeners();
        setupVisibilityListeners();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
    }

    private void initializeMenuItems() {
        menuItems = new HashMap<>();

        List<MenuDto> menus = menuService.getAllMenus();

        for (MenuDto menu : menus) {
            if (menu.isAvailable() && menu.getStock() > 0) {
                menuItems.put(menu.getName(), menu);
            }
        }
    }

    private void initializeComponents() {
        // Existing components...
        String[] columnNames = {"Name", "Quantity", "Price", "Total"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionTable = new JTable(tableModel);
        transactionTable.setFont(derivedFont);
        transactionTable.setRowHeight(derivedFont.getSize() + 8);
        transactionTable.getTableHeader().setFont(derivedFont.deriveFont(Font.BOLD));
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transactionTable.getTableHeader().setReorderingAllowed(false);

        transactionTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        transactionTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        transactionTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        transactionTable.getColumnModel().getColumn(3).setPreferredWidth(100);

        itemComboBox = new JComboBox<>(menuItems.keySet().toArray(new String[0]));
        itemComboBox.setFont(derivedFont);
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        quantitySpinner.setFont(derivedFont);
        ((JSpinner.DefaultEditor) quantitySpinner.getEditor()).getTextField().setFont(derivedFont);

        addButton = new JButton("Add Item");
        addButton.setFont(derivedFont);
        removeButton = new JButton("Remove Item");
        removeButton.setFont(derivedFont);
        processButton = new JButton("Process Transaction");
        processButton.setFont(derivedFont);
        clearButton = new JButton("Clear All");
        clearButton.setFont(derivedFont);

        totalLabel = new JLabel("Total: Rp 0.00");
        totalLabel.setFont(derivedFont.deriveFont(Font.BOLD, 16f));
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        menuStockLabel = new JLabel("Stock: 0");
        menuStockLabel.setFont(derivedFont);
        if (!menuItems.isEmpty()) {
            String firstItem = itemComboBox.getItemAt(0);
            if (firstItem != null) {
                MenuDto firstMenu = menuItems.get(firstItem);
                menuStockLabel.setText("Stock: " + firstMenu.getStock());
            }
        }

        // Initialize missing components
        paidAmountField = new CurrencyTextField();
        paidAmountField.setFont(derivedFont);
        paidLabel = new JLabel("Paid: Rp 0.00");
        paidLabel.setFont(derivedFont);
        changeLabel = new JLabel("Change: Rp 0.00");
        changeLabel.setFont(derivedFont);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        // Input panel (existing code)
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Item"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Item:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(itemComboBox, gbc);

        // Add stock label to the right of itemComboBox
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(menuStockLabel, gbc);

        gbc.gridx = 3;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Qty:"), gbc);

        gbc.gridx = 4;
        gbc.gridy = 0;
        inputPanel.add(quantitySpinner, gbc);

        gbc.gridx = 5;
        gbc.gridy = 0;
        inputPanel.add(addButton, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // Table panel (existing code)
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Transaction Items"));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with payment info
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(removeButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(processButton);

        // Payment panel
        JPanel paymentPanel = new JPanel(new GridBagLayout());
        paymentPanel.setBorder(BorderFactory.createTitledBorder("Payment"));

        GridBagConstraints payGbc = new GridBagConstraints();
        payGbc.insets = new Insets(5, 5, 5, 5);

        payGbc.gridx = 0;
        payGbc.gridy = 0;
        paymentPanel.add(new JLabel("Paid Amount:"), payGbc);

        payGbc.gridx = 1;
        payGbc.gridy = 0;
        paymentPanel.add(paidAmountField, payGbc);

        payGbc.gridx = 0;
        payGbc.gridy = 1;
        paymentPanel.add(paidLabel, payGbc);

        payGbc.gridx = 1;
        payGbc.gridy = 1;
        paymentPanel.add(changeLabel, payGbc);

        bottomPanel.add(buttonPanel, BorderLayout.WEST);
        bottomPanel.add(totalLabel, BorderLayout.CENTER);
        bottomPanel.add(paymentPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void addEventListeners() {
        // Add item button
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addItem();
            }
        });

        // Remove item button
        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeSelectedItem();
            }
        });

        // Clear all button
        clearButton.addActionListener(e -> clearAllItems());

        // Add combo box selection listener to update stock label
        itemComboBox.addActionListener(e -> updateStockLabel());

        // Process transaction button
        processButton.addActionListener(e -> processTransaction());

        // Paid amount field listener
        paidAmountField.addActionListener(e -> updatePaymentInfo());

        // Add key listener for real-time update
        paidAmountField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                updatePaymentInfo();
            }
        });
    }

    private void setupVisibilityListeners() {
        // Reload menu data when panel becomes visible
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    refreshMenuData();
                }
            }
        });

        // Also reload when component is added to a visible container
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                refreshMenuData();
            }
        });
    }

    /**
     * Force refresh menu data from the service and update combo box
     */
    public void refreshMenuData() {
        String currentSelection = (String) itemComboBox.getSelectedItem();
        initializeMenuItems();
        updateComboBox();

        // Try to maintain the previous selection if it still exists
        if (currentSelection != null && menuItems.containsKey(currentSelection)) {
            itemComboBox.setSelectedItem(currentSelection);
        }

        updateStockLabel();
    }

    private void updateComboBox() {
        // Remove all items and add updated menu items
        itemComboBox.removeAllItems();
        for (String menuName : menuItems.keySet()) {
            itemComboBox.addItem(menuName);
        }

        // Update stock label for the first item if any items exist
        if (itemComboBox.getItemCount() > 0) {
            updateStockLabel();
        } else {
            menuStockLabel.setText("Stock: 0");
        }
    }

    private void updateStockLabel() {
        String selectedItem = (String) itemComboBox.getSelectedItem();
        if (selectedItem != null && menuItems.containsKey(selectedItem)) {
            MenuDto selectedMenu = menuItems.get(selectedItem);
            menuStockLabel.setText("Stock: " + selectedMenu.getStock());
        } else {
            menuStockLabel.setText("Stock: 0");
        }
    }

    private void updateMenuStock(String itemName, int quantityChange) {
        MenuDto menu = menuItems.get(itemName);
        if (menu != null) {
            int newStock = menu.getStock() + quantityChange;
            menu.setStock(newStock);

            // Update the stock label if this is the currently selected item
            String selectedItem = (String) itemComboBox.getSelectedItem();
            if (itemName.equals(selectedItem)) {
                menuStockLabel.setText("Stock: " + newStock);
            }
        }
    }

    private void addItem() {
        String selectedItem = (String) itemComboBox.getSelectedItem();
        int quantity = (Integer) quantitySpinner.getValue();
        MenuDto menu = menuItems.get(selectedItem);

        if (selectedItem != null && menu != null) {
            // Check if enough stock is available
            if (menu.getStock() < quantity) {
                JOptionPane.showMessageDialog(this,
                        "Not enough stock! Available: " + menu.getStock(),
                        "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double total = menu.getPrice() * quantity;

            // Cek apakah item sudah ada di tabel
            boolean found = false;
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (tableModel.getValueAt(i, 0).equals(selectedItem)) {
                    // Check if adding more quantity exceeds available stock
                    int existingQty = (Integer) tableModel.getValueAt(i, 1);
                    int totalRequestedQty = existingQty + quantity;
                    int originalStock = menu.getStock() + existingQty; // Original stock before any deduction

                    if (totalRequestedQty > originalStock) {
                        JOptionPane.showMessageDialog(this,
                                "Not enough stock! Available: " + (originalStock - existingQty),
                                "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    // Update quantity dan total
                    int newQty = existingQty + quantity;
                    double newTotal = menu.getPrice() * newQty;

                    tableModel.setValueAt(newQty, i, 1);
                    tableModel.setValueAt("Rp " + currencyFormat.format(newTotal), i, 3);
                    found = true;
                    break;
                }
            }

            if (!found) {
                // Tambah item baru
                Object[] rowData = {
                        selectedItem,
                        quantity,
                        "Rp " + currencyFormat.format(menu.getPrice()),
                        "Rp " + currencyFormat.format(total)
                };
                tableModel.addRow(rowData);
            }

            // Decrease stock
            updateMenuStock(selectedItem, -quantity);

            updateTotal();
            quantitySpinner.setValue(1); // Reset quantity
        }
    }

    private void removeSelectedItem() {
        int selectedRow = transactionTable.getSelectedRow();
        if (selectedRow >= 0) {
            // Get item details before removing
            String itemName = (String) tableModel.getValueAt(selectedRow, 0);
            int quantity = (Integer) tableModel.getValueAt(selectedRow, 1);

            // Restore stock
            updateMenuStock(itemName, quantity);

            tableModel.removeRow(selectedRow);
            updateTotal();
        } else {
            JOptionPane.showMessageDialog(this, "Select menu want to delete!",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearAllItems() {
        if (tableModel.getRowCount() > 0) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Yakin ingin menghapus semua item?",
                    "Confirm Clear", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Restore stock for all items before clearing
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    String itemName = (String) tableModel.getValueAt(i, 0);
                    int quantity = (Integer) tableModel.getValueAt(i, 1);
                    updateMenuStock(itemName, quantity);
                }

                tableModel.setRowCount(0);
                paidAmountField.setCurrencyValue(0);
                updateTotal();
                updatePaymentInfo();
            }
        }
    }

    private void processTransaction() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada item untuk diproses!",
                    "Empty Transaction", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Hitung total
        double total = calculateTotal();

        // Tampilkan konfirmasi
        StringBuilder message = new StringBuilder();
        message.append("Detail Transaksi:\n\n");

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String name = (String) tableModel.getValueAt(i, 0);
            int qty = (Integer) tableModel.getValueAt(i, 1);
            String price = (String) tableModel.getValueAt(i, 2);
            String itemTotal = (String) tableModel.getValueAt(i, 3);

            message.append(String.format("%s x%d = %s\n", name, qty, itemTotal));
        }

        message.append("\nTotal: Rp ").append(currencyFormat.format(total));
        message.append("\n\nProses transaksi?");

        int confirm = JOptionPane.showConfirmDialog(SwingUtilities.getWindowAncestor(this), message.toString(),
                "Confirm Transaction", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            List<CreateTransactionItemDto> transactionItemDtos = tableModel.getDataVector().stream()
                    .map(row -> {
                        String name = (String) ((Vector<?>) row).get(0);
                        int quantity = (Integer) ((Vector<?>) row).get(1);
                        double price = Double.parseDouble(((String) ((Vector<?>) row).get(2)).replace("Rp ", "").replace(",", "").replace(".", ""));
                        MenuDto menu = menuItems.get(name);
                        return new CreateTransactionItemDto(menu.getId(), quantity, price);
                    }).toList();
            CreateTransactionDto transactionDto = new CreateTransactionDto(
                    getCurrentTotal(),
                    getPaidAmountValue(),
                    authService.getCurrentUser().getId(),
                    transactionItemDtos
            );

            try {
                TransactionDto transaction = this.transactionService.createTransaction(transactionDto);

                TransactionDetailDialog transactionDetailDialog = new TransactionDetailDialog((JFrame) SwingUtilities.getWindowAncestor(this), transaction);
                transactionDetailDialog.setVisible(true);

                // Clear table setelah transaksi (don't restore stock - transaction is complete)
                tableModel.setRowCount(0);
                paidAmountField.setCurrencyValue(0);
                updateTotal();
                updatePaymentInfo();
            } catch (ConstraintViolationException exception) {
                StringBuilder errorMessage = new StringBuilder("Validation errors:\n");

                for (var violation : exception.getConstraintViolations()) {
                    errorMessage.append(violation.getPropertyPath()).append(": ").append(violation.getMessage()).append("\n");
                }

                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), errorMessage.toString(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Error processing transaction: " + e.getMessage(),
                        "Transaction Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private double calculateTotal() {
        double total = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String name = (String) tableModel.getValueAt(i, 0);
            int quantity = (Integer) tableModel.getValueAt(i, 1);
            MenuDto menu = menuItems.get(name);

            if (menu != null) {
                total += menu.getPrice() * quantity;
            }
        }
        return total;
    }

    private void updateTotal() {
        double total = calculateTotal();
        totalLabel.setText("Total: Rp " + currencyFormat.format(total));
        updatePaymentInfo(); // Update payment info ketika total berubah
    }

    private void updatePaymentInfo() {
        double paidAmount = getPaidAmount();
        double total = calculateTotal();
        double change = paidAmount - total;

        paidLabel.setText("Paid: Rp " + currencyFormat.format(paidAmount));

        if (change >= 0) {
            changeLabel.setText("Change: Rp " + currencyFormat.format(change));
            changeLabel.setForeground(Color.BLUE);
        } else {
            changeLabel.setText("Less than: Rp " + currencyFormat.format(Math.abs(change)));
            changeLabel.setForeground(Color.RED);
        }
    }

    private double getPaidAmount() {
        try {
            String text = paidAmountField.getText().trim();
            if (text.isEmpty()) return 0.0;
            return Double.parseDouble(text.replace("Rp ", "").replace(",", "").replace(".", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    // Method untuk menambah item menu (jika diperlukan)
//    public void addMenuItem(String name, double price) {
//        menuItems.put(name, price);
//        itemComboBox.addItem(name);
//    }

    // Method untuk mendapatkan data transaksi saat ini
    public Object[][] getCurrentTransactionData() {
        int rowCount = tableModel.getRowCount();
        Object[][] data = new Object[rowCount][4];

        for (int i = 0; i < rowCount; i++) {
            for (int j = 0; j < 4; j++) {
                data[i][j] = tableModel.getValueAt(i, j);
            }
        }

        return data;
    }

    // Method untuk mendapatkan total transaksi
    public double getCurrentTotal() {
        return calculateTotal();
    }

    // Method untuk mendapatkan paid amount
    public double getPaidAmountValue() {
        return getPaidAmount();
    }

    // Method untuk mendapatkan change
    public double getChangeValue() {
        return getPaidAmount() - calculateTotal();
    }

    // Method untuk reset payment fields
    public void resetPaymentFields() {
        paidAmountField.setCurrencyValue(0);
        updatePaymentInfo();
    }
}

