package com.retech.retech.util;

import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;

/**
 * Loads the bundled Inter font (SIL Open Font License, see fonts/Inter-OFL-LICENSE.txt) so the
 * UI looks the same on every computer. After loading, style.css can use -fx-font-family: "Inter".
 */
public final class FontLoader {

    private static final String FONT_PATH = "/com/retech/retech/fonts/";
    private static final String[] FONT_FILES = {
            "Inter-Regular.ttf", "Inter-Medium.ttf", "Inter-SemiBold.ttf", "Inter-Bold.ttf"};

    private FontLoader() {
    }

    public static void load() {
        for (String file : FONT_FILES) {
            try (InputStream in = FontLoader.class.getResourceAsStream(FONT_PATH + file)) {
                if (in != null) {
                    Font.loadFont(in, 13);
                }
            } catch (IOException e) {
                // Not fatal: JavaFX falls back to the system font.
                System.err.println("Could not load font " + file + ": " + e.getMessage());
            }
        }
    }
}
