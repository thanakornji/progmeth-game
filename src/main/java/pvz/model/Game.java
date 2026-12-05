package pvz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** All game rules. No JavaFX in here, so JUnit can test it directly. */
public class Game {
    public static final int ROWS = 5;
    public static final int COLS = 9;
    /** Default number of aliens. The menu lets the player pick another number. */
    public static final int TOTAL_ALIENS = 15;

    public enum State { PLAYING, WON, LOST }

    private final Defender[][] grid = new Defender[ROWS][COLS];
    private final List<Alien> aliens = new ArrayList<>();
    private final List<Bolt> bolts = new ArrayList<>();
    private final Map<DefenderType, Double> cooldowns = new EnumMap<>(DefenderType.class);
    private final Random random = new Random();
    private final boolean autoEvents; // false in tests: no random aliens / sky energy
    private final int totalAliens;    // how many aliens come in this game

    private int energy = 150;
    private State state = State.PLAYING;
    private double skyEnergyTimer = 0;
    private double spawnTimer = 10; // first alien after 10 s
    private int spawned = 0;

    // Receives game events (used for sound and effects). Default does nothing, so tests are unaffected.
    private GameListener listener = new GameListener() { };

    public Game() { this(true, TOTAL_ALIENS); }

    public Game(boolean autoEvents) { this(autoEvents, TOTAL_ALIENS); }

    public Game(int totalAliens) { this(true, totalAliens); }

    public Game(boolean autoEvents, int totalAliens) {
        this.autoEvents = autoEvents;
        this.totalAliens = Math.max(1, totalAliens);
        for (DefenderType t : DefenderType.values()) cooldowns.put(t, 0.0);
    }

    public void setListener(GameListener listener) {
        this.listener = (listener == null) ? new GameListener() { } : listener;
    }

    // ---------- player actions ----------

    public boolean placeDefender(DefenderType type, int row, int col) {
        if (state != State.PLAYING) return false;
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return false;
        if (grid[row][col] != null) return false;
        if (!isReady(type)) return false;
        energy -= type.getCost();
        Defender d = type.create(col, row);
        grid[row][col] = d;
        cooldowns.put(type, type.getCooldown());
        listener.onDefenderPlaced(d);
        return true;
    }

    /** True if the card has recharged and the player can afford it. */
    public boolean isReady(DefenderType type) {
        return cooldowns.get(type) <= 0 && energy >= type.getCost();
    }

    // ---------- called by game objects ----------

    public void addEnergy(int amount) { energy += amount; }

    public void addBolt(Bolt bolt) {
        bolts.add(bolt);
        listener.onBoltFired(bolt);
    }

    public void addAlien(Alien alien) { aliens.add(alien); }

    /** Called by a Bolt when it hits an alien. */
    public void alienHit(Alien alien) { listener.onAlienHit(alien); }

    /**
     * Area damage around a defender (used by the bomb). Hits aliens in the same row and the
     * rows next to it, within {@code range} cells sideways. The source is destroyed too.
     */
    public void explode(Defender source, int damage, double range) {
        double centerX = source.getX() + 0.5;
        for (Alien z : aliens) {
            double alienX = z.getX() + Alien.WIDTH / 2;
            if (Math.abs(z.getRow() - source.getRow()) <= 1 && Math.abs(alienX - centerX) <= range) {
                z.takeDamage(damage);
            }
        }
        source.takeDamage(source.getMaxHealth());
        listener.onExplosion(source);
    }

    public boolean hasAlienAhead(int row, double x) {
        for (Alien z : aliens) {
            if (z.getRow() == row && !z.isDead() && z.getX() >= x && z.getX() < COLS) return true;
        }
        return false;
    }

    // ---------- main loop ----------

    public void update(double dt) {
        if (state != State.PLAYING) return;

        for (DefenderType t : DefenderType.values()) {
            cooldowns.put(t, Math.max(0, cooldowns.get(t) - dt));
        }
        if (autoEvents) runAutoEvents(dt);

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] != null) grid[r][c].update(dt, this);
            }
        }
        for (Alien z : new ArrayList<>(aliens)) z.update(dt, this);
        for (Bolt p : new ArrayList<>(bolts)) p.update(dt, this);

        removeDeadObjects();
        checkEndConditions();
    }

    private void runAutoEvents(double dt) {
        skyEnergyTimer += dt;
        if (skyEnergyTimer >= 8) {
            energy += 25;
            skyEnergyTimer = 0;
        }
        spawnTimer -= dt;
        if (spawnTimer <= 0 && spawned < totalAliens) {
            aliens.add(randomAlien(random.nextInt(ROWS)));
            spawned++;
            spawnTimer = Math.max(4.0, 12.0 - spawned * 0.5); // waves get faster
        }
    }

    private Alien randomAlien(int row) {
        double r = random.nextDouble();
        if (spawned < 3 || r < 0.40) return new ScoutAlien(row);
        if (r < 0.65) return new ArmoredAlien(row);
        if (r < 0.85) return new SpeedyAlien(row);
        return new HeavyAlien(row);
    }

    private void removeDeadObjects() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] != null && grid[r][c].isDead()) grid[r][c] = null;
            }
        }
        for (Alien z : aliens) {
            if (z.isDead()) listener.onAlienDied(z);
        }
        aliens.removeIf(Alien::isDead);
        bolts.removeIf(Bolt::isUsed);
    }

    private void checkEndConditions() {
        for (Alien z : aliens) {
            if (z.getX() < 0) {
                state = State.LOST;
                listener.onGameEnded(state);
                return;
            }
        }
        if (autoEvents && spawned >= totalAliens && aliens.isEmpty()) {
            state = State.WON;
            listener.onGameEnded(state);
        }
    }

    // ---------- read-only access for the view and tests ----------

    public int getEnergy() { return energy; }
    public State getState() { return state; }
    public int getTotalAliens() { return totalAliens; }
    public int getAliensLeft() { return totalAliens - spawned + aliens.size(); }
    public List<Alien> getAliens() { return Collections.unmodifiableList(aliens); }
    public List<Bolt> getBolts() { return Collections.unmodifiableList(bolts); }

    public Defender getDefender(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return null;
        return grid[row][col];
    }

    public double getCooldownLeft(DefenderType type) { return cooldowns.get(type); }
}
