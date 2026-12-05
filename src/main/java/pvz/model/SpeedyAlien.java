package pvz.model;

public class SpeedyAlien extends Alien {
    public SpeedyAlien(int row) { super(row, 70, 0.45); }
    @Override public int getDamage() { return 15; }
    @Override public String getName() { return "Speedy"; }
}
