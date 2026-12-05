package pvz.model;

public class ArmoredAlien extends Alien {
    public ArmoredAlien(int row) { super(row, 200, 0.25); }
    @Override public String getName() { return "Armored"; }
}
