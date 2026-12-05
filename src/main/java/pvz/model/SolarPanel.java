package pvz.model;

public class SolarPanel extends Defender implements Producer {
    private double timer = 0;

    public SolarPanel(int col, int row) { super(col, row, 80); }

    @Override public int getEnergyAmount() { return 25; }
    @Override public double getProduceInterval() { return 7.0; }
    @Override public String getName() { return "Solar"; }

    @Override
    public void update(double dt, Game game) {
        timer += dt;
        if (timer >= getProduceInterval()) {
            game.addEnergy(getEnergyAmount());
            timer = 0;
        }
    }
}
