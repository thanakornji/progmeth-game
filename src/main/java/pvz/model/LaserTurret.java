package pvz.model;

public class LaserTurret extends Defender implements Attacker {
    private double timer = 0;

    public LaserTurret(int col, int row) { super(col, row, 100); }

    @Override public int getDamage() { return 20; }
    @Override public double getAttackInterval() { return 1.4; }
    @Override public String getName() { return "Laser"; }

    @Override
    public void update(double dt, Game game) {
        if (timer < getAttackInterval()) timer += dt;
        if (timer >= getAttackInterval() && game.hasAlienAhead(getRow(), getX())) {
            game.addBolt(new Bolt(getX() + 0.8, getRow(), getDamage()));
            timer = 0;
        }
    }
}
