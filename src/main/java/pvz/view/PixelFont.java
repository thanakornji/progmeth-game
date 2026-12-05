package pvz.view;

import java.io.IOException;
import java.io.InputStream;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * The "Press Start 2P" pixel font (SIL Open Font License, see resources/fonts/OFL.txt).
 * Use sizes that are multiples of 8 (8, 16, 24, 32 ...) so the letters stay sharp.
 * If the font file cannot be loaded, a bold monospaced font is used instead.
 */
final class PixelFont {
    private static final String FAMILY = "Press Start 2P";
    private static boolean tried = false;
    private static boolean loaded = false;

    private PixelFont() { }

    static Font of(double size) {
        if (!tried) {
            tried = true;
            try (InputStream in = PixelFont.class.getResourceAsStream("/fonts/PressStart2P-Regular.ttf")) {
                if (in != null) loaded = Font.loadFont(in, 8) != null;
            } catch (IOException e) {
                loaded = false;
            }
            if (!loaded) System.err.println("Pixel font not found, using Monospaced");
        }
        return loaded ? Font.font(FAMILY, size) : Font.font("Monospaced", FontWeight.BOLD, size);
    }
}
