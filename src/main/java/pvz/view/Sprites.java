package pvz.view;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

/** Turns the text sprites of SpriteData into crisp JavaFX images and caches them. */
final class Sprites {
    /** Screen pixels per art pixel for the big (16 x 16) sprites. */
    static final int PX = 5;

    private static final Map<String, Image> cache = new HashMap<>();

    private Sprites() { }

    static Image get(String name, int scale, boolean frozen) {
        String key = name + "@" + scale + (frozen ? "f" : "");
        Image img = cache.get(key);
        if (img == null) {
            img = build(name, scale, frozen);
            cache.put(key, img);
        }
        return img;
    }

    static void draw(GraphicsContext g, String name, int scale, double x, double y) {
        g.drawImage(get(name, scale, false), Math.round(x), Math.round(y));
    }

    private static Image build(String name, int scale, boolean frozen) {
        String[] rows = SpriteData.get(name);
        WritableImage img = new WritableImage(rows[0].length() * scale, rows.length * scale);
        PixelWriter pw = img.getPixelWriter();
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                char c = rows[y].charAt(x);
                if (c == '.') continue;
                int rgb = SpriteData.PALETTE.get(c);
                if (frozen) rgb = SpriteData.freeze(rgb);
                int argb = 0xFF000000 | rgb;
                for (int dy = 0; dy < scale; dy++) {
                    for (int dx = 0; dx < scale; dx++) {
                        pw.setArgb(x * scale + dx, y * scale + dy, argb);
                    }
                }
            }
        }
        return img;
    }

    /** Checkerboard of coloured blocks: the classic 8-bit way to fake a dark/transparent shade. */
    static Image dither(int w, int h, int block, int rgb) {
        String key = "dither" + w + "x" + h + "b" + block + "c" + rgb;
        Image img = cache.get(key);
        if (img == null) {
            WritableImage wi = new WritableImage(w, h);
            PixelWriter pw = wi.getPixelWriter();
            int argb = 0xFF000000 | rgb;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    if (((x / block) + (y / block)) % 2 == 0) pw.setArgb(x, y, argb);
                }
            }
            img = wi;
            cache.put(key, img);
        }
        return img;
    }
}
