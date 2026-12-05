package pvz.model;

public class Bolt extends GameObject {
    private static final double SPEED = 5.0; // cells per second
    private final int damage;
    private final double slowSeconds; // > 0 means this bolt also slows the alien it hits
    private boolean used = false;

    public Bolt(double x, int row, int damage) {
        this(x, row, damage, 0);
    }

    public Bolt(double x, int row, int damage, double slowSeconds) {
        super(x, row);
        this.damage = damage;
        this.slowSeconds = slowSeconds;
    }

    public boolean isUsed() { return used; }
    public double getSlowSeconds() { return slowSeconds; }
    @Override public String getName() { return "Bolt"; }

    @Override
    public void update(double dt, Game game) {
        setX(getX() + SPEED * dt);
        for (Alien z : game.getAliens()) {
            if (z.getRow() == getRow() && !z.isDead()
                    && getX() >= z.getX() && getX() <= z.getX() + Alien.WIDTH) {
                z.takeDamage(damage);
                if (slowSeconds > 0) z.slow(slowSeconds);
                game.alienHit(z);
                used = true;
                return;
            }
        }
        if (getX() > Game.COLS + 1) used = true;
    }
}
