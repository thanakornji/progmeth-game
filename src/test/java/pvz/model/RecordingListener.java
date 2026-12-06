package pvz.model;

/** Test helper: counts the events that a Game reports to its listener. */
class RecordingListener implements GameListener {
    int placed;
    int boltsFired;
    int aliensHit;
    int aliensDied;
    int explosions;
    Game.State endState; // stays null until the game ends

    @Override public void onDefenderPlaced(Defender d) { placed++; }
    @Override public void onBoltFired(Bolt b) { boltsFired++; }
    @Override public void onAlienHit(Alien a) { aliensHit++; }
    @Override public void onAlienDied(Alien a) { aliensDied++; }
    @Override public void onExplosion(Defender d) { explosions++; }
    @Override public void onGameEnded(Game.State state) { endState = state; }
}
