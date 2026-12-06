package pvz.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests Bolt: flying, hitting, frost bolts and leaving the field. */
class BoltTest {

    private Game newGame() { return new Game(false); }

    @Test
    void boltKeepsItsPositionAndRow() {
        Bolt bolt = new Bolt(2.5, 3, 20);
        assertEquals(2.5, bolt.getX(), 1e-9);
        assertEquals(3, bolt.getRow());
        assertEquals("Bolt", bolt.getName());
    }

    @Test
    void boltFliesRightAtFiveCellsPerSecond() {
        Bolt bolt = new Bolt(1.0, 0, 20);
        bolt.update(0.2, newGame());
        assertEquals(2.0, bolt.getX(), 1e-9);
        assertFalse(bolt.isUsed());
    }

    @Test
    void boltHitsAnAlienAndIsUsedUp() {
        Game game = newGame();
        Alien z = new ScoutAlien(0);
        z.setX(5.0);
        game.addAlien(z);
        Bolt bolt = new Bolt(4.9, 0, 20);
        bolt.update(0.1, game);
        assertEquals(80, z.getHealth());
        assertTrue(bolt.isUsed());
    }

    @Test
    void boltOnlyHurtsTheFirstAlienItTouches() {
        Game game = newGame();
        Alien first = new ScoutAlien(0);
        Alien second = new ScoutAlien(0);
        first.setX(5.0);
        second.setX(5.0);
        game.addAlien(first);
        game.addAlien(second);
        new Bolt(4.9, 0, 20).update(0.1, game);
        assertEquals(80, first.getHealth());
        assertEquals(100, second.getHealth());
    }

    @Test
    void boltIgnoresAliensInOtherRows() {
        Game game = newGame();
        Alien z = new ScoutAlien(1);
        z.setX(5.0);
        game.addAlien(z);
        Bolt bolt = new Bolt(4.9, 0, 20);
        bolt.update(0.1, game);
        assertEquals(100, z.getHealth());
        assertFalse(bolt.isUsed());
    }

    @Test
    void boltFliesThroughADeadAlien() {
        Game game = newGame();
        Alien z = new ScoutAlien(0);
        z.setX(5.0);
        z.takeDamage(100);
        game.addAlien(z);
        Bolt bolt = new Bolt(4.9, 0, 20);
        bolt.update(0.1, game);
        assertFalse(bolt.isUsed());
    }

    @Test
    void boltIsUsedUpWhenItLeavesTheField() {
        Bolt bolt = new Bolt(10.5, 0, 20);
        bolt.update(0.2, newGame());
        assertTrue(bolt.isUsed());
    }

    @Test
    void frostBoltAlsoSlowsTheAlien() {
        Game game = newGame();
        Alien z = new ScoutAlien(0);
        z.setX(5.0);
        game.addAlien(z);
        Bolt frost = new Bolt(4.9, 0, 10, 3.0);
        assertEquals(3.0, frost.getSlowSeconds(), 1e-9);
        frost.update(0.1, game);
        assertEquals(90, z.getHealth());
        assertTrue(z.isSlowed());
    }

    @Test
    void normalBoltDoesNotSlow() {
        Bolt bolt = new Bolt(1.0, 0, 20);
        assertEquals(0.0, bolt.getSlowSeconds(), 1e-9);
        Game game = newGame();
        Alien z = new ScoutAlien(0);
        z.setX(5.0);
        game.addAlien(z);
        new Bolt(4.9, 0, 20).update(0.1, game);
        assertFalse(z.isSlowed());
    }
}
