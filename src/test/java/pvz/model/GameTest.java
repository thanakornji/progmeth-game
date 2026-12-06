package pvz.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests the rules in Game: placing robots, energy, cooldowns, spawning, winning, losing and events. */
class GameTest {

    private Game newGame() { return new Game(false); } // no random aliens or sky energy

    // ---------- placing robots ----------

    @Test
    void placingADefenderCostsEnergy() {
        Game game = newGame();
        assertTrue(game.placeDefender(DefenderType.LASER, 2, 3));
        assertEquals(50, game.getEnergy());
        assertNotNull(game.getDefender(2, 3));
    }

    @Test
    void cannotPlaceWithoutEnoughEnergy() {
        Game game = newGame();                                        // 150 energy
        assertTrue(game.placeDefender(DefenderType.LASER, 0, 0));     // -100
        assertTrue(game.placeDefender(DefenderType.SHIELD, 1, 0));    // -50
        assertFalse(game.placeDefender(DefenderType.SOLAR, 2, 0));    // 0 energy left
    }

    @Test
    void cannotPlaceOnOccupiedCell() {
        Game game = newGame();
        assertTrue(game.placeDefender(DefenderType.SOLAR, 0, 0));
        assertFalse(game.placeDefender(DefenderType.SHIELD, 0, 0));
    }

    @Test
    void cannotPlaceOutsideGrid() {
        Game game = newGame();
        assertFalse(game.placeDefender(DefenderType.SHIELD, Game.ROWS, 0));
        assertFalse(game.placeDefender(DefenderType.SHIELD, -1, 0));
        assertFalse(game.placeDefender(DefenderType.SHIELD, 0, Game.COLS));
        assertFalse(game.placeDefender(DefenderType.SHIELD, 0, -1));
    }

    @Test
    void getDefenderOutsideTheGridReturnsNull() {
        Game game = newGame();
        assertNull(game.getDefender(-1, 0));
        assertNull(game.getDefender(0, Game.COLS));
        assertNull(game.getDefender(0, 0)); // empty tile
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
    void cooldownCountsDownAndIsReadyChecksEnergy() {
        Game game = newGame();
        assertTrue(game.isReady(DefenderType.LASER));
        game.placeDefender(DefenderType.LASER, 0, 0);
        assertEquals(5.0, game.getCooldownLeft(DefenderType.LASER), 1e-9);
        game.update(2.0);
        assertEquals(3.0, game.getCooldownLeft(DefenderType.LASER), 1e-9);
        assertFalse(game.isReady(DefenderType.CRYO)); // only 50 energy left, cryo costs 150
    }

    // ---------- energy ----------

    @Test
    void solarPanelProducesEnergy() {
        Game game = newGame();
        game.placeDefender(DefenderType.SOLAR, 0, 0); // 150 - 50 = 100
        game.update(7.1);
        assertEquals(125, game.getEnergy());
    }

    @Test
    void noRandomEventsWhenAutoEventsIsOff() {
        Game game = newGame();
        game.update(30.0);
        assertEquals(150, game.getEnergy());
        assertTrue(game.getAliens().isEmpty());
    }

    @Test
    void skyEnergyArrivesEveryEightSecondsWhenAutoEventsIsOn() {
        Game game = new Game(true);
        game.update(8.1);
        assertEquals(175, game.getEnergy());
    }

    @Test
    void firstAlienArrivesAfterTenSeconds() {
        Game game = new Game(true);
        game.update(9.0);
        assertTrue(game.getAliens().isEmpty());
        game.update(1.5);
        assertEquals(1, game.getAliens().size());
    }

    // ---------- bolts and aliens ----------

    @Test
    void boltDamagesAlien() {
        Game game = newGame();
        Alien z = new ScoutAlien(0);
        game.addAlien(z);
        game.addBolt(new Bolt(8.9, 0, 20));
        game.update(0.1);
        assertEquals(80, z.getHealth());
        assertTrue(game.getBolts().isEmpty());
    }

    @Test
    void boltInOtherRowMissesAlien() {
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
    void laserFiresWhenAlienIsInItsRow() {
        Game game = newGame();
        game.placeDefender(DefenderType.LASER, 0, 0);
        game.addAlien(new ScoutAlien(0));
        game.update(0.1);
        game.update(1.5);
        assertFalse(game.getBolts().isEmpty());
    }

    @Test
    void laserStaysQuietWithoutAlien() {
        Game game = newGame();
        game.placeDefender(DefenderType.LASER, 0, 0);
        game.update(3.0);
        assertTrue(game.getBolts().isEmpty());
    }

    @Test
    void hasAlienAheadOnlySeesLivingAliensInTheSameRowToTheRight() {
        Game game = newGame();
        Alien z = new ScoutAlien(2);
        game.addAlien(z);
        assertFalse(game.hasAlienAhead(2, Game.COLS));  // standing exactly at the edge: not yet on the field
        z.setX(6.0);
        assertTrue(game.hasAlienAhead(2, 3.0));         // in front of a robot at column 3
        assertFalse(game.hasAlienAhead(2, 7.0));        // behind a robot at column 7
        assertFalse(game.hasAlienAhead(1, 3.0));        // other row
        z.takeDamage(100);
        assertFalse(game.hasAlienAhead(2, 3.0));        // dead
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
    void destroyedDefenderIsRemovedFromTheGrid() {
        Game game = newGame();
        game.placeDefender(DefenderType.SOLAR, 0, 8);
        game.getDefender(0, 8).takeDamage(1000);
        game.update(0.01);
        assertNull(game.getDefender(0, 8));
    }

    // ---------- winning and losing ----------

    @Test
    void playerLosesWhenAlienReachesTheBase() {
        Game game = newGame();
        game.addAlien(new ScoutAlien(0));
        for (int i = 0; i < 100; i++) game.update(1.0);
        assertEquals(Game.State.LOST, game.getState());
    }

    @Test
    void nothingCanBePlacedOrUpdatedAfterTheGameIsOver() {
        Game game = newGame();
        game.addAlien(new ScoutAlien(0));
        for (int i = 0; i < 100; i++) game.update(1.0);
        assertEquals(Game.State.LOST, game.getState());
        assertFalse(game.placeDefender(DefenderType.SOLAR, 0, 0));
        int energy = game.getEnergy();
        game.update(10.0);
        assertEquals(energy, game.getEnergy());
    }

    @Test
    void playerWinsWhenEveryAlienIsDefeated() {
        Game game = new Game(1); // automatic events on, a single alien
        game.addEnergy(100000);
        for (int step = 0; step < 4000 && game.getState() == Game.State.PLAYING; step++) {
            for (int row = 0; row < Game.ROWS; row++) game.placeDefender(DefenderType.LASER, row, 0);
            game.update(0.05);
        }
        assertEquals(Game.State.WON, game.getState());
    }

    // ---------- number of aliens ----------

    @Test
    void numberOfAliensCanBeChosen() {
        assertEquals(Game.TOTAL_ALIENS, new Game().getTotalAliens());
        assertEquals(40, new Game(40).getTotalAliens());
        assertEquals(40, new Game(40).getAliensLeft());
        assertEquals(3, new Game(false, 3).getAliensLeft());
    }

    @Test
    void thereIsAlwaysAtLeastOneAlien() {
        assertEquals(1, new Game(0).getTotalAliens());
        assertEquals(1, new Game(-5).getTotalAliens());
    }

    // ---------- listener ----------

    @Test
    void listenerIsToldAboutPlacingFiringHittingAndDying() {
        Game game = newGame();
        RecordingListener events = new RecordingListener();
        game.setListener(events);

        game.placeDefender(DefenderType.LASER, 0, 0);
        assertEquals(1, events.placed);

        game.addAlien(new ScoutAlien(1));
        game.addBolt(new Bolt(8.9, 1, 100));
        assertEquals(1, events.boltsFired);

        game.update(0.1);
        assertEquals(1, events.aliensHit);
        assertEquals(1, events.aliensDied);
    }

    @Test
    void listenerIsToldWhenTheGameEnds() {
        Game game = newGame();
        RecordingListener events = new RecordingListener();
        game.setListener(events);
        game.addAlien(new ScoutAlien(0));
        for (int i = 0; i < 100; i++) game.update(1.0);
        assertEquals(Game.State.LOST, events.endState);
    }

    @Test
    void gameWorksWithoutAListener() {
        Game game = newGame();
        game.setListener(null);
        assertTrue(game.placeDefender(DefenderType.SOLAR, 0, 0));
    }

    // ---------- read-only views ----------

    @Test
    void alienAndBoltListsCannotBeChangedFromOutside() {
        Game game = newGame();
        assertThrows(UnsupportedOperationException.class, () -> game.getAliens().add(new ScoutAlien(0)));
        assertThrows(UnsupportedOperationException.class, () -> game.getBolts().add(new Bolt(0, 0, 1)));
    }
}
