package com.pbo.tugasbesar.ui.dialogs;

import com.pbo.tugasbesar.dtos.transaction.TransactionDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionItemDto;
import com.pbo.tugasbesar.entities.Transaction;
import com.pbo.tugasbesar.entities.TransactionItem;
import com.pbo.tugasbesar.services.TransactionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TransactionDetailDialog extends JDialog {
    private final TransactionDto transaction;
    private JTable itemTable;
    private DefaultTableModel itemTableModel;

    public TransactionDetailDialog(JFrame parent, TransactionDto transaction) {
        super(parent, "Detail Transaksi", true);
        this.transaction = transaction;
        initializeDialog();
        loadTransactionItems();
    }

    private void initializeDialog() {
        setLayout(new BorderLayout());
        setSize(600, 500);
        setLocationRelativeTo(getParent());

        // Transaction info panel
        JPanel infoPanel = createTransactionInfoPanel();
        add(infoPanel, BorderLayout.NORTH);

        // Items table
        JPanel itemsPanel = createItemsPanel();
        add(itemsPanel, BorderLayout.CENTER);

        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Tutup");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createTransactionInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Informasi Transaksi"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Transaction ID
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("ID Transaksi:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(transaction.getId().toString()), gbc);

        // Date
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Tanggal:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(transaction.getCreatedAt().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))), gbc);

        // User
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Kasir:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(transaction.getUser().getUsername()), gbc);

        // Total Amount
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Total:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(String.format("Rp %.2f", transaction.getTotalAmount())), gbc);

        // Paid Amount
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Bayar:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(String.format("Rp %.2f", transaction.getPaidAmount())), gbc);

        // Change Amount
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Kembalian:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(String.format("Rp %.2f", transaction.getChangeAmount())), gbc);

        return panel;
    }

    private JPanel createItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Detail Item"));

        String[] columnNames = {"Nama Menu", "Kategori", "Harga", "Qty", "Subtotal"};
        itemTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(itemTableModel);
        itemTable.setRowHeight(25);
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(itemTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadTransactionItems() {
        try {
            List<TransactionItemDto> items = transaction.getItems();
            itemTableModel.setRowCount(0);

            for (TransactionItemDto item : items) {
                Object[] row = {
                        item.getMenu().getName(),
                        item.getMenu().getCategory().toString(),
                        String.format("Rp %.2f", item.getPrice()),
                        item.getQuantity(),
                        String.format("Rp %.2f", item.getSubtotal())
                };
                itemTableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading transaction items: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
