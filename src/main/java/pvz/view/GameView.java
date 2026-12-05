package pvz.view;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import pvz.model.Alien;
import pvz.model.Bolt;
import pvz.model.BombBot;
import pvz.model.Defender;
import pvz.model.DefenderType;
import pvz.model.Difficulty;
import pvz.model.Game;

/** The game screen in 8-bit style: draws the Game and turns mouse/keyboard input into Game calls. */
public class GameView {
    static final int CELL = 90;
    static final int TOP = 100;
    static final int WIDTH = Game.COLS * CELL;
    static final int HEIGHT = TOP + Game.ROWS * CELL;

    private static final int PACKET_W = 90;
    private static final int GAP = 8;
    private static final int CARD_Y = 6;
    private static final int CARD_H = 88;
    private static final double FLASH_TIME = 0.45; // seconds an explosion stays on screen
    private static final Color LANE_A = Color.web("#262b4d");
    private static final Color LANE_B = Color.web("#1f2340");

    private final Difficulty difficulty;
    private final Runnable onMenu;
    private final List<double[]> flashes = new ArrayList<>(); // {centerX, centerY, timeLeft}

    private Game game;
    private DefenderType selected = null;
    private AnimationTimer loop;
    private double anim = 0;                 // seconds, drives the little animations
    private double mouseX = -1, mouseY = -1; // for the tile highlight

    public GameView(Difficulty difficulty, Runnable onMenu) {
        this.difficulty = difficulty;
        this.onMenu = onMenu;
        this.game = newGame();
    }

    /** Creates a game whose events play sounds and show explosions. */
    private Game newGame() {
        Game g = new Game(difficulty.getAlienCount());
        g.setListener(new GameSounds() {
            @Override
            public void onExplosion(Defender d) {
                super.onExplosion(d);
                flashes.add(new double[] {
                    (d.getX() + 0.5) * CELL, TOP + (d.getRow() + 0.5) * CELL, FLASH_TIME });
            }
        });
        return g;
    }

    public Scene createScene() {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext g = canvas.getGraphicsContext2D();
        Scene scene = new Scene(new Group(canvas));

        scene.setOnMouseClicked(e -> onClick(e.getX(), e.getY()));
        scene.setOnMouseMoved(e -> { mouseX = e.getX(); mouseY = e.getY(); });
        scene.setOnMouseExited(e -> { mouseX = -1; mouseY = -1; });
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case DIGIT1 -> select(0);
                case DIGIT2 -> select(1);
                case DIGIT3 -> select(2);
                case DIGIT4 -> select(3);
                case DIGIT5 -> select(4);
                case ESCAPE -> selected = null;
                case R -> restart();
                case M -> backToMenu();
                default -> { }
            }
        });

        loop = new AnimationTimer() {
            private long last = 0;

            @Override
            public void handle(long now) {
                if (last != 0) {
                    double dt = Math.min((now - last) / 1e9, 0.05);
                    anim += dt;
                    game.update(dt);
                    updateFlashes(dt);
                }
                last = now;
                draw(g);
            }
        };
        return scene;
    }

    /** Start the game loop and the background music. */
    public void start() {
        SoundManager.playBgm("bgm.mp3", 0.3);
        loop.start();
    }

    private void restart() {
        game = newGame();
        selected = null;
        flashes.clear();
        SoundManager.playBgm("bgm.mp3", 0.3);
    }

    private void backToMenu() {
        loop.stop();
        SoundManager.stopBgm();
        onMenu.run();
    }

    private void updateFlashes(double dt) {
        for (double[] f : flashes) f[2] -= dt;
        flashes.removeIf(f -> f[2] <= 0);
    }

    // ---------- input ----------

    private void select(int index) {
        DefenderType type = DefenderType.values()[index];
        if (game.isReady(type)) selected = type;
    }

    private void onClick(double x, double y) {
        if (y < TOP) {
            int i = (int) ((x - GAP) / (PACKET_W + GAP));
            if (i >= 0 && i < DefenderType.values().length) select(i);
            return;
        }
        int col = (int) (x / CELL);
        int row = (int) ((y - TOP) / CELL);
        if (selected != null && game.placeDefender(selected, row, col)) selected = null;
    }

    // ---------- drawing ----------

    private static double snap(double v) {
        return Math.round(v / Sprites.PX) * (double) Sprites.PX;
    }

    private void draw(GraphicsContext g) {
        g.setImageSmoothing(false);
        drawField(g);
        drawCards(g);
        drawHud(g);
        drawHover(g);

        for (int r = 0; r < Game.ROWS; r++) {
            for (int c = 0; c < Game.COLS; c++) {
                Defender d = game.getDefender(r, c);
                if (d != null) drawDefender(g, d);
            }
        }
        for (Alien a : game.getAliens()) drawAlien(g, a);
        for (Bolt b : game.getBolts()) drawBolt(g, b);
        drawFlashes(g);
        if (game.getState() != Game.State.PLAYING) drawEndScreen(g);
    }

    private void drawField(GraphicsContext g) {
        g.setFill(PixelUi.BLACK);
        g.fillRect(0, 0, WIDTH, TOP);
        for (int r = 0; r < Game.ROWS; r++) {
            for (int c = 0; c < Game.COLS; c++) {
                g.setFill((r + c) % 2 == 0 ? LANE_A : LANE_B);
                g.fillRect(c * CELL, TOP + r * CELL, CELL, CELL);
            }
        }
        PixelUi.stars(g, anim);
        g.setFill(PixelUi.GRAY);
        g.fillRect(0, TOP - 4, WIDTH, 4);
    }

    private void drawCards(GraphicsContext g) {
        DefenderType[] types = DefenderType.values();
        for (int i = 0; i < types.length; i++) {
            DefenderType t = types[i];
            double px = GAP + i * (PACKET_W + GAP);
            boolean isSelected = (t == selected);

            if (isSelected) {
                PixelUi.panel(g, px, CARD_Y, PACKET_W, CARD_H, PixelUi.CYAN, PixelUi.WHITE, PixelUi.SKY);
            } else {
                PixelUi.panel(g, px, CARD_Y, PACKET_W, CARD_H, PixelUi.LIGHT_GRAY, PixelUi.WHITE, PixelUi.GRAY);
            }
            PixelUi.left(g, String.valueOf(i + 1), px + 9, CARD_Y + 17, 8, PixelUi.BLACK);
            Sprites.draw(g, t.getDisplayName(), 2, px + (PACKET_W - 32) / 2.0, CARD_Y + 10);
            PixelUi.center(g, t.getDisplayName().toUpperCase(), px + PACKET_W / 2.0, CARD_Y + 54, 8, PixelUi.BLACK);

            // cost: little lightning bolt + number
            String cost = String.valueOf(t.getCost());
            double costW = 10 + 4 + cost.length() * 8;
            double cx = px + (PACKET_W - costW) / 2.0;
            Sprites.draw(g, "Energy", 2, cx, CARD_Y + 62);
            PixelUi.left(g, cost, cx + 14, CARD_Y + 69, 8, PixelUi.BLACK);

            // dithered shade: recharging (grows down from the top) or not enough energy
            double fraction = game.getCooldownLeft(t) / t.getCooldown();
            int inner = CARD_H - 8;
            if (fraction > 0) {
                int hh = (int) Math.min(inner, Math.round(inner * fraction / 4.0) * 4);
                Image shade = Sprites.dither(PACKET_W, CARD_H, 4, 0x1a1c2c);
                if (hh > 0) g.drawImage(shade, 4, 4, PACKET_W - 8, hh, px + 4, CARD_Y + 4, PACKET_W - 8, hh);
            } else if (game.getEnergy() < t.getCost()) {
                Image shade = Sprites.dither(PACKET_W, CARD_H, 4, 0x566c86);
                g.drawImage(shade, 4, 4, PACKET_W - 8, inner, px + 4, CARD_Y + 4, PACKET_W - 8, inner);
            }
        }
    }

    private void drawHud(GraphicsContext g) {
        double hx = GAP + DefenderType.values().length * (PACKET_W + GAP);
        double hw = WIDTH - GAP - hx;
        PixelUi.panel(g, hx, CARD_Y, hw, CARD_H, PixelUi.DARK_GRAY, PixelUi.GRAY, PixelUi.NAVY);

        g.drawImage(Sprites.get("Energy", 3, false), hx + 14, CARD_Y + 12);
        PixelUi.left(g, String.valueOf(game.getEnergy()), hx + 40, CARD_Y + 23, 24, PixelUi.YELLOW);
        PixelUi.right(g, difficulty.getDisplayName().toUpperCase(), hx + hw - 14, CARD_Y + 20, 8, PixelUi.LIGHT_GRAY);
        PixelUi.left(g, "ALIENS LEFT " + game.getAliensLeft(), hx + 14, CARD_Y + 47, 16, PixelUi.WHITE);
        PixelUi.left(g, "1-5 PICK  CLICK PLACE", hx + 14, CARD_Y + 64, 8, PixelUi.LIGHT_GRAY);
        PixelUi.left(g, "R RESTART  M MENU", hx + 14, CARD_Y + 75, 8, PixelUi.LIGHT_GRAY);
    }

    /** Yellow frame around the tile under the mouse while a robot card is selected. */
    private void drawHover(GraphicsContext g) {
        if (selected == null || mouseX < 0 || mouseX >= WIDTH || mouseY < TOP || mouseY >= HEIGHT) return;
        int col = (int) (mouseX / CELL);
        int row = (int) ((mouseY - TOP) / CELL);
        if (game.getDefender(row, col) != null) return;
        double x = col * CELL;
        double y = TOP + row * CELL;
        g.setFill(PixelUi.YELLOW);
        g.fillRect(x + 2, y + 2, CELL - 4, 4);
        g.fillRect(x + 2, y + CELL - 6, CELL - 4, 4);
        g.fillRect(x + 2, y + 2, 4, CELL - 4);
        g.fillRect(x + CELL - 6, y + 2, 4, CELL - 4);
    }

    private void drawDefender(GraphicsContext g, Defender d) {
        double x = d.getCol() * CELL + 5;
        double y = TOP + d.getRow() * CELL + 5;
        String name = d.getName();
        String sprite = name;
        if (name.equals("Bomb")) {
            // warning light blinks faster as the fuse burns down
            double fuse = ((BombBot) d).getFuseProgress();
            if (((int) (fuse * 10)) % 2 == 1) sprite = "Bomb2";
        } else if (!name.equals("Shield")) {
            // little idle bob: one art pixel up and down
            if (((int) (anim * 2) + d.getCol() + d.getRow()) % 2 == 1) y -= Sprites.PX;
        }
        Sprites.draw(g, sprite, Sprites.PX, x, y);
        if (d.getHealth() < d.getMaxHealth()) {
            PixelUi.bar(g, d.getCol() * CELL + (CELL - 8 * 6) / 2.0 + 1, TOP + d.getRow() * CELL + 4, 8,
                    (double) d.getHealth() / d.getMaxHealth());
        }
    }

    private void drawAlien(GraphicsContext g, Alien a) {
        double x = snap(a.getX() * CELL - 4);
        double y = TOP + a.getRow() * CELL + 5;
        int frame = ((int) (anim * 4) + a.getRow()) & 1; // two-frame walk
        g.drawImage(Sprites.get(a.getName() + frame, Sprites.PX, a.isSlowed()), x, y);
        PixelUi.bar(g, x + 20, y - 7, 6, (double) a.getHealth() / a.getMaxHealth());
    }

    private void drawBolt(GraphicsContext g, Bolt b) {
        Image img = Sprites.get(b.getSlowSeconds() > 0 ? "CryoBolt" : "LaserBolt", Sprites.PX, false);
        double cx = b.getX() * CELL;
        double cy = TOP + b.getRow() * CELL + 55; // same height as the robot's cannon
        g.drawImage(img, snap(cx - img.getWidth() / 2), snap(cy - img.getHeight() / 2));
    }

    /** Blocky explosion: a circle of 10-pixel squares that grows, then hollows out. */
    private void drawFlashes(GraphicsContext g) {
        final int block = 10;
        for (double[] f : flashes) {
            double p = 1 - f[2] / FLASH_TIME; // 0 -> 1
            int radius = (int) ((0.6 + p) * CELL / block);
            double cx = Math.round(f[0] / block) * (double) block;
            double cy = Math.round(f[1] / block) * (double) block;
            for (int i = -radius; i <= radius; i++) {
                for (int j = -radius; j <= radius; j++) {
                    double d = Math.sqrt(i * i + j * j) / radius;
                    if (d > 1) continue;
                    if (p > 0.5 && d < (p - 0.5) * 1.6) continue;
                    g.setFill(d < 0.35 ? PixelUi.WHITE
                            : (d < 0.65 ? PixelUi.YELLOW : (d < 0.88 ? PixelUi.ORANGE : PixelUi.RED)));
                    g.fillRect(cx + i * block - block / 2.0, cy + j * block - block / 2.0, block, block);
                }
            }
        }
    }

    private void drawEndScreen(GraphicsContext g) {
        g.drawImage(Sprites.dither(WIDTH, HEIGHT, 4, 0x1a1c2c), 0, 0);
        boolean won = game.getState() == Game.State.WON;
        double pw = 560;
        double ph = 210;
        double px = (WIDTH - pw) / 2;
        double py = (HEIGHT - ph) / 2;
        PixelUi.panel(g, px, py, pw, ph, PixelUi.DARK_GRAY, PixelUi.GRAY, PixelUi.NAVY);
        PixelUi.center(g, won ? "YOU WIN!" : "GAME OVER", WIDTH / 2.0 + 4, py + 64, 40, PixelUi.BLACK);
        PixelUi.center(g, won ? "YOU WIN!" : "GAME OVER", WIDTH / 2.0, py + 60, 40,
                won ? PixelUi.LIME : PixelUi.RED);
        PixelUi.center(g, won ? "THE ALIENS RETREAT" : "THE ALIENS INVADED", WIDTH / 2.0, py + 112, 16, PixelUi.WHITE);
        if (((int) (anim * 2)) % 2 == 0) {
            PixelUi.center(g, "R RETRY    M MENU", WIDTH / 2.0, py + 164, 16, PixelUi.YELLOW);
        }
    }
}
