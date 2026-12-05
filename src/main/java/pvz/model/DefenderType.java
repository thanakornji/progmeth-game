package pvz.model;

/** The robot cards: cost, recharge time and a factory for each defender. */
public enum DefenderType {
    LASER("Laser", 100, 5.0),
    SOLAR("Solar", 50, 5.0),
    SHIELD("Shield", 50, 15.0),
    CRYO("Cryo", 150, 7.0),
    BOMB("Bomb", 125, 20.0);

    private final String displayName;
    private final int cost;
    private final double cooldown;

    DefenderType(String displayName, int cost, double cooldown) {
        this.displayName = displayName;
        this.cost = cost;
        this.cooldown = cooldown;
    }

    public String getDisplayName() { return displayName; }
    public int getCost() { return cost; }
    public double getCooldown() { return cooldown; }

    public Defender create(int col, int row) {
        return switch (this) {
            case LASER -> new LaserTurret(col, row);
            case SOLAR -> new SolarPanel(col, row);
            case SHIELD -> new ShieldWall(col, row);
            case CRYO -> new CryoBot(col, row);
            case BOMB -> new BombBot(col, row);
        };
    }
}
