package com.pbo.tugasbesar.ui.panels;

import com.pbo.tugasbesar.dtos.transaction.TransactionDto;
import com.pbo.tugasbesar.services.TransactionService;
import com.pbo.tugasbesar.ui.components.TextField;
import com.pbo.tugasbesar.ui.dialogs.TransactionDetailDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class TransactionHistoryPanel extends JPanel {
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private List<TransactionDto> transactions;
    private TextField searchField;
    private JPanel searchPanel;
    private JPanel topTablePanel;
    private final TransactionService transactionService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Timer searchTimer;
    private static final int SEARCH_DELAY = 300; // milliseconds
    private List<TransactionDto> cachedTransactions = new ArrayList<>();
    private boolean dataLoaded = false;

    public TransactionHistoryPanel(TransactionService transactionService) {
        this.transactionService = transactionService;
        initializeComponents();
        setupVisibilityListeners();
        loadTransactionData();
    }

    private void setupVisibilityListeners() {
        // Reload data when panel becomes visible
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    refreshData();
                }
            }
        });

        // Also reload when component is added to a visible container
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                refreshData();
            }
        });
    }

    /**
     * Force refresh data from the service
     */
    public void refreshData() {
        dataLoaded = false;
        cachedTransactions.clear();
        loadTransactionData();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        // Title
        JLabel titleLabel = new JLabel("Riwayat Transaksi", JLabel.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Search components with refresh button
        searchField = new TextField();
        searchField.setLabelText("Search by Transaction ID");
        searchField.setPlaceholderText("Enter transaction ID to search...");

        // Add search functionality with DocumentListener (following MenuPanel pattern)
        searchTimer = new Timer(SEARCH_DELAY, e -> filterTransactionData(searchField.getText()));
        searchTimer.setRepeats(false);
        searchField.getTextField().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                if (searchTimer != null) {
                    searchTimer.stop();
                }
                searchTimer = new Timer(SEARCH_DELAY, evt -> filterTransactionData(searchField.getText()));
                searchTimer.setRepeats(false);
                searchTimer.start();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                if (searchTimer != null) {
                    searchTimer.stop();
                }
                searchTimer = new Timer(SEARCH_DELAY, evt -> filterTransactionData(searchField.getText()));
                searchTimer.setRepeats(false);
                searchTimer.start();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                if (searchTimer != null) {
                    searchTimer.stop();
                }
                searchTimer = new Timer(SEARCH_DELAY, evt -> filterTransactionData(searchField.getText()));
                searchTimer.setRepeats(false);
                searchTimer.start();
            }
        });

        searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topTablePanel = new JPanel(new BorderLayout());

        // Add refresh button
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(refreshButton.getFont().deriveFont(11f));
        refreshButton.addActionListener(e -> refreshData());

        JPanel searchAndRefreshPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchAndRefreshPanel.add(searchField);
        searchAndRefreshPanel.add(refreshButton);

        searchPanel.add(searchAndRefreshPanel);
        topTablePanel.add(searchPanel, BorderLayout.WEST);

        // Table setup
        String[] columnNames = {"ID", "Tanggal", "User", "Total", "Bayar", "Kembalian", "Detail"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only detail button column is editable
            }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setFont(transactionTable.getFont().deriveFont(12f));
        transactionTable.getTableHeader().setFont(transactionTable.getTableHeader().getFont().deriveFont(Font.BOLD, 12f));
        transactionTable.setRowHeight(35);
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Set column widths
        transactionTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID
        transactionTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Date
        transactionTable.getColumnModel().getColumn(2).setPreferredWidth(100); // User
        transactionTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Total
        transactionTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Paid
        transactionTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // Change
        transactionTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // Detail button

        // Set button renderer and editor for detail column
        transactionTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        transactionTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));

        // Scroll pane with table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.add(topTablePanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Transaksi"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
    }

    private void filterTransactionData(String searchText) {
        tableModel.setRowCount(0);

        if (searchText.trim().isEmpty()) {
            loadTransactionData(); // This will use cached data
            return;
        }

        String searchLower = searchText.toLowerCase().trim();

        // Filter from cached data instead of calling service
        Object[][] filteredData = cachedTransactions.stream()
                .filter(transaction -> transaction.getId().toLowerCase().contains(searchLower))
                .map(this::mapTransactionToTableRow)
                .toArray(Object[][]::new);

        for (Object[] row : filteredData) {
            tableModel.addRow(row);
        }
    }

    private void loadTransactionData() {
        // Load data from service only once or when cache is invalidated
        if (!dataLoaded) {
            try {
                cachedTransactions = transactionService.getAllTransactions();
                dataLoaded = true;
            } catch (Exception e) {
                log.error("Error loading transaction data", e);
                JOptionPane.showMessageDialog(this,
                        "Error loading transaction data: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        updateTableData();
    }

    private void updateTableData() {
        tableModel.setRowCount(0);
        Object[][] data = cachedTransactions.stream()
                .map(this::mapTransactionToTableRow)
                .toArray(Object[][]::new);

        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }

    private Object[] mapTransactionToTableRow(TransactionDto transaction) {
        return new Object[]{
                transaction.getId(),
                transaction.getCreatedAt().format(DATE_FORMATTER),
                transaction.getUser().getUsername(),
                String.format("Rp %.2f", transaction.getTotalAmount()),
                String.format("Rp %.2f", transaction.getPaidAmount()),
                String.format("Rp %.2f", transaction.getChangeAmount()),
                "Detail"
        };
    }

    private void showTransactionDetail(TransactionDto transaction) {
        TransactionDetailDialog dialog = new TransactionDetailDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                transaction
        );
        dialog.setVisible(true);
    }

    // Button renderer for detail column
    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setText("Detail");
            setFont(getFont().deriveFont(11f));
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                                                                boolean isSelected, boolean hasFocus, int row, int column) {
            if (isSelected) {
                setForeground(table.getSelectionForeground());
                setBackground(table.getSelectionBackground());
            } else {
                setForeground(table.getForeground());
                setBackground(UIManager.getColor("Button.background"));
            }
            return this;
        }
    }

    // Button editor for detail column
    private class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int selectedRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setFont(button.getFont().deriveFont(11f));
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public java.awt.Component getTableCellEditorComponent(JTable table, Object value,
                                                              boolean isSelected, int row, int column) {
            if (isSelected) {
                button.setForeground(table.getSelectionForeground());
                button.setBackground(table.getSelectionBackground());
            } else {
                button.setForeground(table.getForeground());
                button.setBackground(table.getBackground());
            }
            label = (value == null) ? "Detail" : value.toString();
            button.setText(label);
            isPushed = true;
            selectedRow = row;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed && selectedRow >= 0 && selectedRow < cachedTransactions.size()) {
                // Find the transaction in filtered results
                String transactionId = (String) tableModel.getValueAt(selectedRow, 0);
                TransactionDto selectedTransaction = cachedTransactions.stream()
                        .filter(t -> t.getId().equals(transactionId))
                        .findFirst()
                        .orElse(null);

                if (selectedTransaction != null) {
                    SwingUtilities.invokeLater(() -> showTransactionDetail(selectedTransaction));
                }
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}
