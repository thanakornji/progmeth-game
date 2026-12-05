package pvz.model;

public abstract class Defender extends GameObject implements Damageable {
    private int health;
    private final int maxHealth;

    protected Defender(int col, int row, int health) {
        super(col, row);
        this.health = health;
        this.maxHealth = health;
    }

    public int getCol() { return (int) getX(); }

    @Override public void takeDamage(int amount) { health = Math.max(0, health - amount); }
    @Override public int getHealth() { return health; }
    @Override public int getMaxHealth() { return maxHealth; }
}
