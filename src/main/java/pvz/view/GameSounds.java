package pvz.view;

import pvz.model.Alien;
import pvz.model.Bolt;
import pvz.model.Defender;
import pvz.model.Game;
import pvz.model.GameListener;

/** Plays a sound for each game event. */
public class GameSounds implements GameListener {
    @Override public void onDefenderPlaced(Defender d) { SoundManager.playEffect("place.wav", 0.8); }
    @Override public void onAlienHit(Alien a)          { SoundManager.playEffect("hit.wav", 0.4); }
    @Override public void onAlienDied(Alien a)         { SoundManager.playEffect("alien_die.wav", 0.7); }
    @Override public void onExplosion(Defender d)      { SoundManager.playEffect("explode.wav", 0.9); }

    @Override
    public void onBoltFired(Bolt b) {
        if (b.getSlowSeconds() > 0) {
            SoundManager.playEffect("laser.wav", 0.3, 0.6); // same file, lower pitch for the frost bolt
        } else {
            SoundManager.playEffect("laser.wav", 0.3);
        }
    }

    @Override
    public void onGameEnded(Game.State state) {
        SoundManager.stopBgm();
        SoundManager.playEffect(state == Game.State.WON ? "win.wav" : "lose.wav", 1.0);
    }
}
