package pvz.model;

/** Anything that changes over time. */
public interface Updatable {
    void update(double dt, Game game);
}
