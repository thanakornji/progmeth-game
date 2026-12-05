package pvz.model;

/** Game tells the outside world what happened. Model stays free of JavaFX. */
public interface GameListener {
    default void onDefenderPlaced(Defender d) { }
    default void onBoltFired(Bolt b) { }
    default void onAlienHit(Alien a) { }
    default void onAlienDied(Alien a) { }
    default void onExplosion(Defender d) { }
    default void onGameEnded(Game.State state) { }
}
