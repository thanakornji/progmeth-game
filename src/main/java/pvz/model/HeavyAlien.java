package pvz.model;

public class HeavyAlien extends Alien {
    public HeavyAlien(int row) { super(row, 450, 0.22); }
    @Override public String getName() { return "Heavy"; }
}
