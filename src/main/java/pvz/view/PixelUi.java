package pvz.view;

import java.util.Random;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/** Helpers for the 8-bit look: palette, beveled panels, pixel text, segmented bars, stars. */
final class PixelUi {
    // Sweetie-16 palette (same colours as the sprites)
    static final Color BLACK = Color.web("#1a1c2c");
    static final Color PURPLE = Color.web("#5d275d");
    static final Color RED = Color.web("#b13e53");
    static final Color ORANGE = Color.web("#ef7d57");
    static final Color YELLOW = Color.web("#ffcd75");
    static final Color LIME = Color.web("#a7f070");
    static final Color GREEN = Color.web("#38b764");
    static final Color TEAL = Color.web("#257179");
    static final Color NAVY = Color.web("#29366f");
    static final Color BLUE = Color.web("#3b5dc9");
    static final Color SKY = Color.web("#41a6f6");
    static final Color CYAN = Color.web("#73eff7");
    static final Color WHITE = Color.web("#f4f4f4");
    static final Color LIGHT_GRAY = Color.web("#94b0c2");
    static final Color GRAY = Color.web("#566c86");
    static final Color DARK_GRAY = Color.web("#333c57");

    private static final int[][] STARS = new int[80][3]; // x, y, brightness

    static {
        Random random = new Random(8);
        for (int[] s : STARS) {
            s[0] = random.nextInt(GameView.WIDTH / 4) * 4;
            s[1] = random.nextInt(GameView.HEIGHT / 4) * 4;
            s[2] = random.nextInt(3);
        }
    }

    private PixelUi() { }

    /** Panel with a black outline, notched corners and a light/dark bevel. */
    static void panel(GraphicsContext g, double x, double y, double w, double h,
                      Color fill, Color light, Color dark) {
        final double b = 4;
        g.setFill(BLACK);
        g.fillRect(x + b, y, w - 2 * b, h);
        g.fillRect(x, y + b, w, h - 2 * b);
        g.setFill(fill);
        g.fillRect(x + b, y + b, w - 2 * b, h - 2 * b);
        g.setFill(light);
        g.fillRect(x + b, y + b, w - 2 * b, b);
        g.fillRect(x + b, y + b, b, h - 2 * b);
        g.setFill(dark);
        g.fillRect(x + b, y + h - 2 * b, w - 2 * b, b);
        g.fillRect(x + w - 2 * b, y + b, b, h - 2 * b);
    }

    private static void text(GraphicsContext g, String s, double x, double y, int size,
                             Color color, TextAlignment align) {
        g.setFont(PixelFont.of(size));
        g.setTextAlign(align);
        g.setTextBaseline(VPos.CENTER); // y is the vertical middle of the text
        g.setFill(color);
        g.fillText(s, Math.round(x), Math.round(y));
    }

    static void center(GraphicsContext g, String s, double x, double y, int size, Color color) {
        text(g, s, x, y, size, color, TextAlignment.CENTER);
    }

    static void left(GraphicsContext g, String s, double x, double y, int size, Color color) {
        text(g, s, x, y, size, color, TextAlignment.LEFT);
    }

    static void right(GraphicsContext g, String s, double x, double y, int size, Color color) {
        text(g, s, x, y, size, color, TextAlignment.RIGHT);
    }

    /** Health bar made of small blocks. */
    static void bar(GraphicsContext g, double x, double y, int segments, double ratio) {
        double r = Math.max(0, Math.min(1, ratio));
        int filled = (int) Math.ceil(r * segments);
        g.setFill(BLACK);
        g.fillRect(x - 2, y - 2, segments * 6 + 3, 10);
        Color c = r > 0.5 ? LIME : (r > 0.25 ? YELLOW : RED);
        for (int i = 0; i < segments; i++) {
            g.setFill(i < filled ? c : PURPLE);
            g.fillRect(x + i * 6, y, 5, 6);
        }
    }

    /** Twinkling square stars for the background. */
    static void stars(GraphicsContext g, double anim) {
        for (int i = 0; i < STARS.length; i++) {
            if (((int) (anim * 2) + i) % 9 == 0) continue; // twinkle off
            int[] s = STARS[i];
            g.setFill(s[2] == 0 ? DARK_GRAY : (s[2] == 1 ? GRAY : LIGHT_GRAY));
            g.fillRect(s[0], s[1], 4, 4);
        }
    }
}
