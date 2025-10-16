package com.pbo.tugasbesar.ui.components;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.util.Locale;

public class CurrencyTextField extends JTextField {
    private String currencySymbol = "Rp";
    private DecimalFormat formatter;

    public CurrencyTextField() {
        this(15);
    }

    public CurrencyTextField(int columns) {
        super(columns);
        initializeField();
    }

    private void initializeField() {
        formatter = new DecimalFormat("#,###");
        formatter.setDecimalFormatSymbols(
                new java.text.DecimalFormatSymbols(
                        Locale.forLanguageTag("id-ID")
                )
        );

        setLayout(new BorderLayout());
        setHorizontalAlignment(JTextField.LEFT);

        // Border default + inset kiri minimal (untuk caret area)
        setBorder(new CompoundBorder(
                getBorder(),
                new EmptyBorder(0, 5, 0, 5)
        ));

        ((AbstractDocument) getDocument())
                .setDocumentFilter(new CurrencyDocumentFilter());

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                formatCurrency();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        FontMetrics fm = g2d.getFontMetrics(getFont());
        int labelY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;

        g2d.setColor(Color.GRAY);
        g2d.drawString(currencySymbol, 8, labelY);
        g2d.dispose();
    }

    @Override
    public Insets getInsets() {
        Insets in = super.getInsets();
        FontMetrics fm = getFontMetrics(getFont());
        int symbolWidth = fm.stringWidth(currencySymbol);
        int extraPadding = 8;  // space between symbol and text
        in.left += symbolWidth + extraPadding;
        return in;
    }


    private void formatCurrency() {
        String text = getText().replaceAll("[^\\d]", ""); // Hapus semua non-digit

        if (!text.isEmpty()) {
            try {
                long value = Long.parseLong(text);
                String formatted = formatter.format(value);

                // Update text tanpa trigger listener lagi
                String currentText = getText();
                if (!currentText.equals(formatted)) {
                    SwingUtilities.invokeLater(() -> {
                        setText(formatted);
                        setCaretPosition(getText().length());
                    });
                }
            } catch (NumberFormatException e) {
                // Handle jika parsing gagal
            }
        }
    }

    // Method untuk mendapatkan nilai numerik
    public long getCurrencyValue() {
        String text = getText().replaceAll("[^\\d]", "");
        try {
            return text.isEmpty() ? 0 : Long.parseLong(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Method untuk set nilai currency
    public void setCurrencyValue(long value) {
        setText(formatter.format(value));
    }

    // Document filter untuk membatasi input hanya angka
    private class CurrencyDocumentFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            if (string != null && string.matches("\\d+")) {
                super.insertString(fb, offset, string, attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (text != null && (text.matches("\\d*") || text.matches("\\d{1,3}(\\.\\d{3})*"))) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }
}