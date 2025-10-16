package com.pbo.tugasbesar.managers;

import com.pbo.tugasbesar.ui.dialogs.ErrorDialog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Component
public class FontManagerImpl implements FontManager {
    private static final Logger logger = LoggerFactory.getLogger(FontManagerImpl.class);
    private final Map<String, Font> fontCache = new HashMap<String, Font>();

    @Override
    public Font get(String fontName) {
        if (fontCache.containsKey(fontName)) {
            return fontCache.get(fontName);
        }

        try (InputStream inputStream = FontManagerImpl.class.getResourceAsStream("/fonts/" + fontName)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Font file not found: " + fontName);
            }

            Font font = Font.createFont(Font.TRUETYPE_FONT, inputStream);
            fontCache.put(fontName, font);

            return font;
        } catch (IOException | IllegalArgumentException | FontFormatException e) {
            String errorMessage = "Failed to load font: " + fontName;
            logger.error(errorMessage, e);

            new ErrorDialog(null, "Runtime Exception", errorMessage, e).setVisible(true);

            return null;
        }
    }
}
