package pvz.model;

/** Anything that produces energy over time. */
public interface Producer {
    int getEnergyAmount();
    double getProduceInterval();
}
