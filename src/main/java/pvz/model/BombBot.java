package pvz.model;

/** One-shot robot: explodes shortly after it is placed and hurts every alien around it. */
public class BombBot extends Defender {
    private static final double FUSE = 1.2;   // seconds until it explodes
    private static final int DAMAGE = 300;
    private static final double RANGE = 1.5;  // cells, measured sideways from the bomb's centre
    private double timer = 0;

    public BombBot(int col, int row) { super(col, row, 100); }

    @Override public String getName() { return "Bomb"; }

    /** 0.0 just placed ... 1.0 about to explode (used by the view for the blinking light). */
    public double getFuseProgress() { return Math.min(1.0, timer / FUSE); }

    @Override
    public void update(double dt, Game game) {
        timer += dt;
        if (timer >= FUSE && !isDead()) {
            game.explode(this, DAMAGE, RANGE);
        }
    }
}
