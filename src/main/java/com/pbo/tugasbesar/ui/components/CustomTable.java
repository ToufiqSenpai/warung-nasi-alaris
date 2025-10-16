package com.pbo.tugasbesar.ui.components;

import com.pbo.tugasbesar.managers.FontManagerImpl;
import com.pbo.tugasbesar.ui.dialogs.EditableForm;
import com.pbo.tugasbesar.ui.dialogs.FormDialog;
import com.pbo.tugasbesar.ui.dialogs.WarningDialog;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

@Slf4j
public class CustomTable<EF extends FormDialog & EditableForm> extends JTable {
    private static final Font ICON_FONT = loadIconFont();
    private static final String EDIT_ICON = "\ue3c9";
    private static final String DELETE_ICON = "\ue872";
    private static final String OPTIONS_COLUMN_NAME = "Options";

    private static final Color EDIT_BUTTON_COLOR = new Color(7, 19, 255);
    private static final Color DELETE_BUTTON_COLOR = new Color(229, 10, 10);
    private static final Dimension BUTTON_SIZE = new Dimension(25, 25);
    private static final int ROW_HEIGHT = 30;
    private static final int OPTIONS_COLUMN_WIDTH = 120;

    private Function<Map<String, Object>, String> dynamicDeleteMessageFunction;
    private final EF editDialog;
    private final WarningDialog deleteDialog;

    public CustomTable(EF editDialog, WarningDialog deleteDialog) {
        this.editDialog = editDialog;
        this.deleteDialog = deleteDialog;

        initializeTable();
        configureDialogs();
    }

    private static Font loadIconFont() {
        return new FontManagerImpl().get("MaterialIconsRound-Regular.otf");
    }

    private void initializeTable() {
        setModel(new DefaultTableModel());
        setRowHeight(ROW_HEIGHT);
    }

    private void configureDialogs() {
        editDialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
    }

    private void addOptionsColumnIfNotExists() {
        DefaultTableModel model = (DefaultTableModel) getModel();

        if (hasOptionsColumn(model)) {
            return;
        }

        model.addColumn(OPTIONS_COLUMN_NAME);
        configureOptionsColumn();
    }

    private boolean hasOptionsColumn(DefaultTableModel model) {
        for (int i = 0; i < model.getColumnCount(); i++) {
            if (OPTIONS_COLUMN_NAME.equals(model.getColumnName(i))) {
                return true;
            }
        }
        return false;
    }

    private void configureOptionsColumn() {
        int optionsColumnIndex = getModel().getColumnCount() - 1;
        TableColumn optionsColumn = getColumnModel().getColumn(optionsColumnIndex);

        optionsColumn.setCellRenderer(new ButtonPanelRenderer());
        optionsColumn.setCellEditor(new ButtonPanelEditor());

        optionsColumn.setPreferredWidth(OPTIONS_COLUMN_WIDTH);
        optionsColumn.setMinWidth(OPTIONS_COLUMN_WIDTH);
        optionsColumn.setMaxWidth(OPTIONS_COLUMN_WIDTH);
    }

    @Override
    public void setModel(TableModel dataModel) {
        super.setModel(dataModel);

        if (dataModel instanceof DefaultTableModel) {
            addOptionsColumnIfNotExists();
        }
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return isOptionsColumn(column);
    }

    public void setDynamicDeleteMessage(Function<Map<String, Object>, String> messageFunction) {
        dynamicDeleteMessageFunction = messageFunction;
    }

    private boolean isOptionsColumn(int column) {
        return OPTIONS_COLUMN_NAME.equals(getColumnName(column));
    }

    public Map<String, Object> getSelectedRowData() {
        int selectedRow = getSelectedRow();

        if (selectedRow != -1) {
            int modelRow = convertRowIndexToModel(selectedRow);

            Map<String, Object> rowMap = new HashMap<>();

            for (int col = 0; col < getColumnCount(); col++) {
                String columnName = getColumnName(col);
                Object value = getModel().getValueAt(modelRow, col);
                rowMap.put(columnName, value);
            }

            rowMap.remove("Options"); // Remove the options column from the map

            return rowMap;
        } else {
            return null;
        }
    }

    // Rest of the code remains the same...
    private static class ButtonFactory {
        public static JButton createButton(String icon, Color backgroundColor) {
            JButton button = new JButton(icon);
            button.setPreferredSize(BUTTON_SIZE);
            button.setMargin(new Insets(2, 2, 2, 2));
            button.setFocusPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setFont(ICON_FONT.deriveFont(16f));
            button.setForeground(Color.WHITE);
            button.setBackground(backgroundColor);
            return button;
        }

        public static JButton createEditButton() {
            return createButton(EDIT_ICON, EDIT_BUTTON_COLOR);
        }

        public static JButton createDeleteButton() {
            return createButton(DELETE_ICON, DELETE_BUTTON_COLOR);
        }
    }

    private class ButtonPanelRenderer extends JPanel implements TableCellRenderer {
        private final JButton editButton;
        private final JButton deleteButton;

        public ButtonPanelRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 2));

            editButton = ButtonFactory.createEditButton();
            deleteButton = ButtonFactory.createDeleteButton();

            add(editButton);
            add(deleteButton);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    private class ButtonPanelEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel;
        private final JButton editButton;
        private final JButton deleteButton;
        private int currentRow;

        public ButtonPanelEditor() {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
            editButton = ButtonFactory.createEditButton();
            deleteButton = ButtonFactory.createDeleteButton();

            panel.add(editButton);
            panel.add(deleteButton);

            setupActionListeners();
        }

        private void setupActionListeners() {
            editButton.addActionListener(createEditActionListener());
            deleteButton.addActionListener(createDeleteActionListener());
        }

        private ActionListener createEditActionListener() {
            return e -> {
                showEditDialog();
                fireEditingStopped();
            };
        }

        private ActionListener createDeleteActionListener() {
            return e -> {
                showDeleteDialog();
                fireEditingCanceled();
            };
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            currentRow = row;
            panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }

        private void showEditDialog() {
            editDialog.setVisible(true, getSelectedRowData());
        }

        private void showDeleteDialog() {
            String warningMessage;

            if (dynamicDeleteMessageFunction != null) {
                Map<String, Object> rowData = getSelectedRowData();
                warningMessage = dynamicDeleteMessageFunction.apply(rowData);
            } else {
                warningMessage = "Are you sure you want to delete this row?";
            }

            deleteDialog.setMessage(warningMessage);
            deleteDialog.setVisible(true);
        }
    }
}