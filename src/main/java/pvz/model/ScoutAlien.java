package pvz.model;

public class ScoutAlien extends Alien {
    public ScoutAlien(int row) { super(row, 100, 0.25); }
    @Override public String getName() { return "Scout"; }
}
