package com.pbo.tugasbesar.ui.components;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class CurrencyDocumentFilter extends DocumentFilter {
    private DecimalFormat format;

    public CurrencyDocumentFilter() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        format = new DecimalFormat("#,###", symbols);
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
            throws BadLocationException {
        if (string == null) return;

        StringBuilder sb = new StringBuilder();
        for (char c : string.toCharArray()) {
            if (Character.isDigit(c)) {
                sb.append(c);
            }
        }

        if (sb.length() > 0) {
            super.insertString(fb, offset, sb.toString(), attr);
            formatText(fb);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        if (text == null) return;

        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isDigit(c)) {
                sb.append(c);
            }
        }

        super.replace(fb, offset, length, sb.toString(), attrs);
        formatText(fb);
    }

    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        super.remove(fb, offset, length);
        formatText(fb);
    }

    private void formatText(FilterBypass fb) throws BadLocationException {
        String text = fb.getDocument().getText(0, fb.getDocument().getLength());
        String numbersOnly = text.replaceAll("[^\\d]", "");

        if (!numbersOnly.isEmpty()) {
            long value = Long.parseLong(numbersOnly);
            String formatted = format.format(value);

            fb.getDocument().remove(0, fb.getDocument().getLength());
            fb.getDocument().insertString(0, formatted, null);
        }
    }
}