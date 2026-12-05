package pvz.view;

import java.util.function.Consumer;
import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import pvz.model.Difficulty;

/** 8-bit start menu: title, difficulty (Easy / Normal / Hard), START and QUIT. */
public class MenuView {
    private static final int W = GameView.WIDTH;
    private static final int H = GameView.HEIGHT;

    private static final int DIFF_W = 200;
    private static final int DIFF_H = 56;
    private static final int DIFF_GAP = 20;
    private static final int DIFF_Y = 315;
    private static final int START_W = 360;
    private static final int START_H = 68;
    private static final int START_X = (W - START_W) / 2;
    private static final int START_Y = 425;
    private static final int QUIT_W = 120;
    private static final int QUIT_H = 36;
    private static final int QUIT_X = W - QUIT_W - 16;
    private static final int QUIT_Y = H - QUIT_H - 16;

    private static final int NONE = -1;
    private static final int START = 100;
    private static final int QUIT = 101;

    private final Consumer<Difficulty> onStart;
    private final Runnable onQuit;
    private Difficulty selected;
    private int hover = NONE; // 0..2 = difficulty buttons, START, QUIT
    private double anim = 0;
    private AnimationTimer loop;

    public MenuView(Difficulty initial, Consumer<Difficulty> onStart, Runnable onQuit) {
        this.selected = initial;
        this.onStart = onStart;
        this.onQuit = onQuit;
    }

    public Scene createScene() {
        Canvas canvas = new Canvas(W, H);
        GraphicsContext g = canvas.getGraphicsContext2D();
        Scene scene = new Scene(new Group(canvas));

        scene.setOnMouseMoved(e -> hover = hit(e.getX(), e.getY()));
        scene.setOnMouseExited(e -> hover = NONE);
        scene.setOnMouseClicked(e -> {
            int id = hit(e.getX(), e.getY());
            Difficulty[] all = Difficulty.values();
            if (id >= 0 && id < all.length) selected = all[id];
            else if (id == START) onStart.accept(selected);
            else if (id == QUIT) onQuit.run();
        });
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case LEFT, A -> move(-1);
                case RIGHT, D -> move(1);
                case ENTER, SPACE -> onStart.accept(selected);
                default -> { }
            }
        });

        loop = new AnimationTimer() {
            private long last = 0;

            @Override
            public void handle(long now) {
                if (last != 0) anim += (now - last) / 1e9;
                last = now;
                draw(g);
            }
        };
        return scene;
    }

    public void start() { loop.start(); }

    public void stop() { loop.stop(); }

    private void move(int step) {
        int n = Difficulty.values().length;
        selected = Difficulty.values()[(selected.ordinal() + step + n) % n];
    }

    // ---------- layout ----------

    private static double diffX(int i) {
        int n = Difficulty.values().length;
        double x0 = (W - (n * DIFF_W + (n - 1) * DIFF_GAP)) / 2.0;
        return x0 + i * (DIFF_W + DIFF_GAP);
    }

    private static boolean inside(double x, double y, double bx, double by, double bw, double bh) {
        return x >= bx && x < bx + bw && y >= by && y < by + bh;
    }

    private int hit(double x, double y) {
        for (int i = 0; i < Difficulty.values().length; i++) {
            if (inside(x, y, diffX(i), DIFF_Y, DIFF_W, DIFF_H)) return i;
        }
        if (inside(x, y, START_X, START_Y, START_W, START_H)) return START;
        if (inside(x, y, QUIT_X, QUIT_Y, QUIT_W, QUIT_H)) return QUIT;
        return NONE;
    }

    // ---------- drawing ----------

    private void draw(GraphicsContext g) {
        g.setImageSmoothing(false);
        g.setFill(PixelUi.BLACK);
        g.fillRect(0, 0, W, H);
        PixelUi.stars(g, anim);

        // title
        title(g, "ROBOT", 75, 64, PixelUi.CYAN, PixelUi.BLUE);
        title(g, "VS", 145, 32, PixelUi.YELLOW, PixelUi.ORANGE);
        title(g, "ALIENS", 215, 64, PixelUi.LIME, PixelUi.GREEN);

        // robot and alien facing each other, with a two-frame animation
        final int big = 7; // bigger art pixels for the title sprites
        double robotY = 95 - (((int) (anim * 2)) % 2 == 1 ? big : 0);
        Sprites.draw(g, "Laser", big, W / 2.0 - 290, robotY);
        Sprites.draw(g, "Scout" + (((int) (anim * 4)) & 1), big, W / 2.0 + 180, 95);

        // difficulty
        PixelUi.center(g, "SELECT DIFFICULTY", W / 2.0, 285, 16, PixelUi.YELLOW);
        Difficulty[] all = Difficulty.values();
        for (int i = 0; i < all.length; i++) {
            double bx = diffX(i);
            boolean sel = (all[i] == selected);
            if (sel) {
                PixelUi.panel(g, bx, DIFF_Y, DIFF_W, DIFF_H, PixelUi.YELLOW, PixelUi.WHITE, PixelUi.ORANGE);
            } else if (hover == i) {
                PixelUi.panel(g, bx, DIFF_Y, DIFF_W, DIFF_H, PixelUi.SKY, PixelUi.CYAN, PixelUi.BLUE);
            } else {
                PixelUi.panel(g, bx, DIFF_Y, DIFF_W, DIFF_H, PixelUi.BLUE, PixelUi.SKY, PixelUi.NAVY);
            }
            Color text = sel ? PixelUi.BLACK : PixelUi.WHITE;
            PixelUi.center(g, all[i].getDisplayName().toUpperCase(), bx + DIFF_W / 2.0, DIFF_Y + DIFF_H / 2.0, 24, text);
            if (sel && ((int) (anim * 3)) % 2 == 0) {
                PixelUi.center(g, ">", bx + 18, DIFF_Y + DIFF_H / 2.0, 16, PixelUi.BLACK);
                PixelUi.center(g, "<", bx + DIFF_W - 18, DIFF_Y + DIFF_H / 2.0, 16, PixelUi.BLACK);
            }
        }
        PixelUi.center(g, "ALIENS: " + selected.getAlienCount(), W / 2.0, 398, 16, PixelUi.WHITE);

        // start
        if (hover == START) {
            PixelUi.panel(g, START_X, START_Y, START_W, START_H, PixelUi.LIME, PixelUi.WHITE, PixelUi.GREEN);
        } else {
            PixelUi.panel(g, START_X, START_Y, START_W, START_H, PixelUi.GREEN, PixelUi.LIME, PixelUi.TEAL);
        }
        PixelUi.center(g, "START", W / 2.0, START_Y + START_H / 2.0, 32, PixelUi.BLACK);

        // quit
        if (hover == QUIT) {
            PixelUi.panel(g, QUIT_X, QUIT_Y, QUIT_W, QUIT_H, PixelUi.ORANGE, PixelUi.YELLOW, PixelUi.RED);
        } else {
            PixelUi.panel(g, QUIT_X, QUIT_Y, QUIT_W, QUIT_H, PixelUi.RED, PixelUi.ORANGE, PixelUi.PURPLE);
        }
        PixelUi.center(g, "QUIT", QUIT_X + QUIT_W / 2.0, QUIT_Y + QUIT_H / 2.0, 16, PixelUi.WHITE);

        PixelUi.center(g, "LEFT/RIGHT: DIFFICULTY    ENTER: START", W / 2.0, 520, 8, PixelUi.LIGHT_GRAY);
    }

    /** Big title text with a stepped 8-bit shadow. */
    private void title(GraphicsContext g, String s, double y, int size, Color color, Color shade) {
        PixelUi.center(g, s, W / 2.0 + 8, y + 8, size, PixelUi.NAVY);
        PixelUi.center(g, s, W / 2.0 + 4, y + 4, size, shade);
        PixelUi.center(g, s, W / 2.0, y, size, color);
    }
}
