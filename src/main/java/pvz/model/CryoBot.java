package pvz.model;

/** Shoots frost bolts: weak damage, but the alien it hits is slowed for a few seconds. */
public class CryoBot extends Defender implements Attacker {
    private static final double SLOW_SECONDS = 3.0;
    private double timer = 0;

    public CryoBot(int col, int row) { super(col, row, 100); }

    @Override public int getDamage() { return 10; }
    @Override public double getAttackInterval() { return 1.4; }
    @Override public String getName() { return "Cryo"; }

    @Override
    public void update(double dt, Game game) {
        if (timer < getAttackInterval()) timer += dt;
        if (timer >= getAttackInterval() && game.hasAlienAhead(getRow(), getX())) {
            game.addBolt(new Bolt(getX() + 0.8, getRow(), getDamage(), SLOW_SECONDS));
            timer = 0;
        }
    }
}
