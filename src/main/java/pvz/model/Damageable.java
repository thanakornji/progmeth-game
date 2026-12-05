package pvz.model;

/** Anything that has health and can be hurt. */
public interface Damageable {
    void takeDamage(int amount);
    int getHealth();
    int getMaxHealth();

    default boolean isDead() {
        return getHealth() <= 0;
    }
}
