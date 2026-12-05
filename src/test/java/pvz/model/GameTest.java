package pvz.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameTest {

    private Game newGame() { return new Game(false); } // no random aliens or sky energy

    @Test
    void placingADefenderCostsEnergy() {
        Game game = newGame();
        assertTrue(game.placeDefender(DefenderType.LASER, 2, 3));
        assertEquals(50, game.getEnergy());
        assertNotNull(game.getDefender(2, 3));
    }

    @Test
    void cannotPlaceWithoutEnoughEnergy() {
        Game game = newGame();                                   // 150 energy
        assertTrue(game.placeDefender(DefenderType.LASER, 0, 0)); // -100
        assertTrue(game.placeDefender(DefenderType.SHIELD, 1, 0));    // -50
        assertFalse(game.placeDefender(DefenderType.SOLAR, 2, 0)); // 0 energy left
    }

    @Test
    void cannotPlaceOnOccupiedCell() {
        Game game = newGame();
        assertTrue(game.placeDefender(DefenderType.SOLAR, 0, 0));
        assertFalse(game.placeDefender(DefenderType.SHIELD, 0, 0));
    }

    @Test
    void cannotPlaceOutsideGrid() {
        assertFalse(newGame().placeDefender(DefenderType.SHIELD, 5, 0));
    }

    @Test
    void cooldownBlocksSecondPlacementUntilRecharged() {
        Game game = newGame();
        assertTrue(game.placeDefender(DefenderType.SHIELD, 0, 0));
        game.addEnergy(100);
        assertFalse(game.placeDefender(DefenderType.SHIELD, 0, 1));
        game.update(DefenderType.SHIELD.getCooldown() + 0.1);
        assertTrue(game.placeDefender(DefenderType.SHIELD, 0, 1));
    }

    @Test
    void energyflowerProducesEnergy() {
        Game game = newGame();
        game.placeDefender(DefenderType.SOLAR, 0, 0); // 150 - 50 = 100
        game.update(7.1);
        assertEquals(125, game.getEnergy());
    }

    @Test
    void peaDamagesAlien() {
        Game game = newGame();
        Alien z = new ScoutAlien(0);
        game.addAlien(z);
        game.addBolt(new Bolt(8.9, 0, 20));
        game.update(0.1);
        assertEquals(80, z.getHealth());
        assertTrue(game.getBolts().isEmpty());
    }

    @Test
    void peaInOtherRowMissesAlien() {
        Game game = newGame();
        Alien z = new ScoutAlien(1);
        game.addAlien(z);
        game.addBolt(new Bolt(8.9, 0, 20));
        game.update(0.1);
        assertEquals(100, z.getHealth());
    }

    @Test
    void deadAlienIsRemoved() {
        Game game = newGame();
        Alien z = new ScoutAlien(0);
        game.addAlien(z);
        z.takeDamage(100);
        game.update(0.01);
        assertTrue(game.getAliens().isEmpty());
    }

    @Test
    void peashooterFiresWhenAlienIsInItsRow() {
        Game game = newGame();
        game.placeDefender(DefenderType.LASER, 0, 0);
        game.addAlien(new ScoutAlien(0));
        game.update(0.1);
        game.update(1.5);
        assertFalse(game.getBolts().isEmpty());
    }

    @Test
    void peashooterStaysQuietWithoutAlien() {
        Game game = newGame();
        game.placeDefender(DefenderType.LASER, 0, 0);
        game.update(3.0);
        assertTrue(game.getBolts().isEmpty());
    }

    @Test
    void alienEatsDefenderInsteadOfWalking() {
        Game game = newGame();
        game.placeDefender(DefenderType.SHIELD, 0, 8);
        Alien z = new ScoutAlien(0);
        game.addAlien(z);
        game.update(0.1);
        double xBefore = z.getX();
        game.update(1.0);
        assertEquals(380, game.getDefender(0, 8).getHealth());
        assertEquals(xBefore, z.getX(), 1e-9);
    }

    @Test
    void playerLosesWhenAlienReachesTheBase() {
        Game game = newGame();
        game.addAlien(new ScoutAlien(0));
        for (int i = 0; i < 100; i++) game.update(1.0);
        assertEquals(Game.State.LOST, game.getState());
    }

    @Test
    void differentAlienTypesHaveDifferentHealth() {
        assertTrue(new ArmoredAlien(0).getMaxHealth() > new ScoutAlien(0).getMaxHealth());
        assertTrue(new HeavyAlien(0).getMaxHealth() > new ArmoredAlien(0).getMaxHealth());
        assertTrue(new SpeedyAlien(0).getMaxHealth() < new ScoutAlien(0).getMaxHealth());
    }
}
