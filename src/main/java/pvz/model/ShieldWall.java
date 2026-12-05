package pvz.model;

public class ShieldWall extends Defender {
    public ShieldWall(int col, int row) { super(col, row, 400); }

    @Override public String getName() { return "Shield"; }

    @Override
    public void update(double dt, Game game) {
        // A wall-nut just stands there and soaks up bites.
    }
}
