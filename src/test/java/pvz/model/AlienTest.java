package pvz.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests Alien and its four subclasses: stats, walking, biting and the slow effect. */
class AlienTest {

    private Game newGame() { return new Game(false); }

    @Test
    void aliensStartOffTheRightEdge() {
        Alien z = new ScoutAlien(2);
        assertEquals(Game.COLS, z.getX(), 1e-9);
        assertEquals(2, z.getRow());
    }

    @Test
    void healthAndNameOfEachType() {
        Alien[] aliens = { new ScoutAlien(0), new ArmoredAlien(0), new SpeedyAlien(0), new HeavyAlien(0) };
        int[] health = { 100, 200, 70, 450 };
        String[] names = { "Scout", "Armored", "Speedy", "Heavy" };
        for (int i = 0; i < aliens.length; i++) {
            assertEquals(health[i], aliens[i].getMaxHealth());
            assertEquals(health[i], aliens[i].getHealth());
            assertEquals(names[i], aliens[i].getName());
        }
    }

    @Test
    void walkingSpeedOfEachType() {
        Game game = newGame();
        Alien[] aliens = { new ScoutAlien(0), new ArmoredAlien(0), new SpeedyAlien(0), new HeavyAlien(0) };
        double[] speed = { 0.25, 0.25, 0.45, 0.22 };
        for (int i = 0; i < aliens.length; i++) {
            aliens[i].update(1.0, game);
            assertEquals(Game.COLS - speed[i], aliens[i].getX(), 1e-9);
        }
    }

    @Test
    void damageReducesHealthButNeverBelowZero() {
        Alien z = new HeavyAlien(0);
        z.takeDamage(100);
        assertEquals(350, z.getHealth());
        assertFalse(z.isDead());
        z.takeDamage(1000);
        assertEquals(0, z.getHealth());
        assertTrue(z.isDead());
    }

    @Test
    void biteDamageIs20ExceptForTheSpeedyAlien() {
        Game game = newGame();
        game.placeDefender(DefenderType.SHIELD, 0, 8);
        game.placeDefender(DefenderType.SOLAR, 1, 8); // different type, so no cooldown problem

        Alien scout = new ScoutAlien(0);
        scout.setX(8.5);
        scout.update(1.0, game);
        assertEquals(380, game.getDefender(0, 8).getHealth());

        Alien speedy = new SpeedyAlien(1);
        speedy.setX(8.5);
        speedy.update(1.0, game);
        assertEquals(80 - 15, game.getDefender(1, 8).getHealth());
    }

    @Test
    void alienDoesNotBiteBeforeTheAttackInterval() {
        Game game = newGame();
        game.placeDefender(DefenderType.SHIELD, 0, 8);
        Alien z = new ScoutAlien(0);
        z.setX(8.5);
        z.update(0.5, game);
        assertEquals(400, game.getDefender(0, 8).getHealth());
    }

    @Test
    void alienWalksOnAfterTheBlockerIsDestroyed() {
        Game game = newGame();
        game.placeDefender(DefenderType.SHIELD, 0, 8);
        game.getDefender(0, 8).takeDamage(400);
        Alien z = new ScoutAlien(0);
        z.setX(8.5);
        z.update(1.0, game);
        assertEquals(8.25, z.getX(), 1e-9);
    }

    // ---------- slow effect ----------

    @Test
    void slowedAlienWalksAtHalfSpeedThenRecovers() {
        Game game = newGame();
        Alien z = new ScoutAlien(0);
        z.slow(1.0);
        assertTrue(z.isSlowed());
        z.update(1.0, game);                         // half speed: 0.125
        assertEquals(8.875, z.getX(), 1e-9);
        assertFalse(z.isSlowed());
        z.update(1.0, game);                         // full speed again: 0.25
        assertEquals(8.625, z.getX(), 1e-9);
    }

    @Test
    void slowKeepsTheLongerTimeAndDoesNotAdd() {
        Alien z = new ScoutAlien(0);
        z.slow(3.0);
        z.slow(1.0);                                  // shorter one must not replace it
        z.update(2.0, newGame());
        assertTrue(z.isSlowed());                     // 1 second left
        z.update(1.5, newGame());
        assertFalse(z.isSlowed());
    }

    @Test
    void slowedAlienBitesHalfAsOften() {
        Game game = newGame();
        game.placeDefender(DefenderType.SHIELD, 0, 8);
        Alien z = new ScoutAlien(0);
        z.setX(8.5);
        z.slow(5.0);
        z.update(1.0, game);
        assertEquals(400, game.getDefender(0, 8).getHealth()); // no bite yet
        z.update(1.0, game);
        assertEquals(380, game.getDefender(0, 8).getHealth()); // bites after 2 seconds
    }

    // ---------- interfaces ----------

    @Test
    void alienIsDamageableAndAnAttacker() {
        Alien z = new ScoutAlien(0);
        assertTrue(z instanceof Damageable);
        assertTrue(z instanceof Attacker);
        assertEquals(20, z.getDamage());
        assertEquals(1.0, z.getAttackInterval(), 1e-9);
    }
}
