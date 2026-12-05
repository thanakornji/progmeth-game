package pvz.model;

public abstract class Alien extends GameObject implements Damageable, Attacker {
    public static final double WIDTH = 0.8; // body width in cells
    private static final double SLOW_FACTOR = 0.5; // a slowed alien moves and bites at half speed

    private int health;
    private final int maxHealth;
    private final double speed; // cells per second
    private double biteTimer = 0;
    private double slowTimer = 0;

    protected Alien(int row, int health, double speed) {
        super(Game.COLS, row); // starts just off the right edge
        this.health = health;
        this.maxHealth = health;
        this.speed = speed;
    }

    @Override public void takeDamage(int amount) { health = Math.max(0, health - amount); }
    @Override public int getHealth() { return health; }
    @Override public int getMaxHealth() { return maxHealth; }
    @Override public int getDamage() { return 20; }
    @Override public double getAttackInterval() { return 1.0; }

    /** Slow this alien down for the given time (does not stack, keeps the longer one). */
    public void slow(double seconds) { slowTimer = Math.max(slowTimer, seconds); }
    public boolean isSlowed() { return slowTimer > 0; }

    @Override
    public void update(double dt, Game game) {
        double factor = isSlowed() ? SLOW_FACTOR : 1.0;
        slowTimer = Math.max(0, slowTimer - dt);

        Defender blocker = game.getDefender(getRow(), (int) Math.floor(getX()));
        if (blocker != null && !blocker.isDead()) {
            biteTimer += dt * factor;
            if (biteTimer >= getAttackInterval()) {
                blocker.takeDamage(getDamage());
                biteTimer = 0;
            }
        } else {
            biteTimer = 0;
            setX(getX() - speed * factor * dt);
        }
    }
}
