package pvz.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests Defender and the five robots: LaserTurret, SolarPanel, ShieldWall, CryoBot and BombBot. */
class RobotTest {

    private Game newGame() { return new Game(false); }

    // ---------- Defender (shared behaviour) ----------

    @Test
    void defenderKnowsItsTile() {
        Defender d = new LaserTurret(3, 2);
        assertEquals(3, d.getCol());
        assertEquals(2, d.getRow());
        assertEquals(3.0, d.getX(), 1e-9);
    }

    @Test
    void defenderDamageNeverMakesHealthNegative() {
        Defender d = new LaserTurret(0, 0);
        assertFalse(d.isDead());
        d.takeDamage(30);
        assertEquals(70, d.getHealth());
        assertEquals(100, d.getMaxHealth());
        d.takeDamage(500);
        assertEquals(0, d.getHealth());
        assertTrue(d.isDead());
    }

    @Test
    void healthAndNameOfEachRobot() {
        Defender[] robots = { new LaserTurret(0, 0), new SolarPanel(0, 0), new ShieldWall(0, 0),
                              new CryoBot(0, 0), new BombBot(0, 0) };
        int[] health = { 100, 80, 400, 100, 100 };
        String[] names = { "Laser", "Solar", "Shield", "Cryo", "Bomb" };
        for (int i = 0; i < robots.length; i++) {
            assertEquals(health[i], robots[i].getMaxHealth());
            assertEquals(names[i], robots[i].getName());
        }
    }

    // ---------- LaserTurret ----------

    @Test
    void laserFiresOnlyAfterItsAttackInterval() {
        Game game = newGame();
        game.placeDefender(DefenderType.LASER, 0, 0);
        game.addAlien(new ScoutAlien(0));
        game.update(1.0);
        assertTrue(game.getBolts().isEmpty());   // 1.0 s is shorter than 1.4 s
        game.update(0.5);
        assertEquals(1, game.getBolts().size());
    }

    @Test
    void laserBoltDoesNormalDamageWithoutSlowing() {
        LaserTurret laser = new LaserTurret(0, 0);
        assertEquals(20, laser.getDamage());
        assertEquals(1.4, laser.getAttackInterval(), 1e-9);
        Game game = newGame();
        game.placeDefender(DefenderType.LASER, 0, 0);
        game.addAlien(new ScoutAlien(0));
        game.update(0.1);   // the alien steps onto the field
        game.update(1.5);
        assertEquals(0.0, game.getBolts().get(0).getSlowSeconds(), 1e-9);
    }

    @Test
    void laserIgnoresAnAlienBehindIt() {
        Game game = newGame();
        game.placeDefender(DefenderType.LASER, 0, 5);
        Alien z = new ScoutAlien(0);
        z.setX(2.0);
        game.addAlien(z);
        game.update(0.5);
        game.update(0.5);
        game.update(0.5);
        assertTrue(game.getBolts().isEmpty());
    }

    // ---------- CryoBot ----------

    @Test
    void cryoBoltDoesLessDamageAndSlowsTheAlien() {
        Game game = newGame();
        assertTrue(game.placeDefender(DefenderType.CRYO, 0, 0));
        Alien z = new ScoutAlien(0);
        z.setX(3.0);
        game.addAlien(z);
        for (int i = 0; i < 25 && !z.isSlowed(); i++) game.update(0.1);
        assertTrue(z.isSlowed());
        assertEquals(90, z.getHealth());
    }

    @Test
    void cryoStats() {
        CryoBot cryo = new CryoBot(0, 0);
        assertEquals(10, cryo.getDamage());
        assertEquals(1.4, cryo.getAttackInterval(), 1e-9);
    }

    // ---------- SolarPanel ----------

    @Test
    void solarPanelProducesEnergyEverySevenSeconds() {
        Game game = newGame();
        SolarPanel panel = new SolarPanel(0, 0);
        panel.update(6.9, game);
        assertEquals(150, game.getEnergy());   // not yet
        panel.update(0.2, game);
        assertEquals(175, game.getEnergy());   // +25
    }

    @Test
    void solarPanelNeverShoots() {
        Game game = newGame();
        game.placeDefender(DefenderType.SOLAR, 0, 0);
        game.addAlien(new ScoutAlien(0));
        game.update(5.0);
        assertTrue(game.getBolts().isEmpty());
    }

    // ---------- ShieldWall ----------

    @Test
    void shieldWallJustStandsThere() {
        Game game = newGame();
        ShieldWall wall = new ShieldWall(0, 0);
        wall.update(10.0, game);
        assertEquals(150, game.getEnergy());
        assertTrue(game.getBolts().isEmpty());
        assertEquals(400, wall.getHealth());
    }

    @Test
    void shieldWallIsNeitherAnAttackerNorAProducer() {
        Defender wall = new ShieldWall(0, 0);
        assertFalse(wall instanceof Attacker);
        assertFalse(wall instanceof Producer);
    }

    // ---------- BombBot ----------

    @Test
    void bombExplodesAfterItsFuseAndHurtsOnlyNearbyAliens() {
        Game game = newGame();
        RecordingListener events = new RecordingListener();
        game.setListener(events);
        assertTrue(game.placeDefender(DefenderType.BOMB, 2, 3));

        Alien nearOtherRow = new ScoutAlien(3);   nearOtherRow.setX(3.5);
        Alien nearSameRow = new HeavyAlien(2);    nearSameRow.setX(4.0);
        Alien farRows = new ScoutAlien(4);        farRows.setX(3.5);
        Alien farSideways = new ScoutAlien(2);    farSideways.setX(8.0);
        game.addAlien(nearOtherRow);
        game.addAlien(nearSameRow);
        game.addAlien(farRows);
        game.addAlien(farSideways);

        for (int i = 0; i < 13; i++) game.update(0.1);   // 1.3 s, fuse is 1.2 s

        assertEquals(1, events.explosions);
        assertNull(game.getDefender(2, 3));               // the bomb is gone
        assertTrue(nearOtherRow.isDead());                // 300 damage kills a scout
        assertEquals(150, nearSameRow.getHealth());       // heavy alien survives with 450 - 300
        assertEquals(100, farRows.getHealth());           // two rows away
        assertEquals(100, farSideways.getHealth());       // too far to the right
    }

    @Test
    void bombDoesNotExplodeBeforeItsFuseIsOver() {
        Game game = newGame();
        BombBot bomb = new BombBot(2, 2);
        assertEquals(0.0, bomb.getFuseProgress(), 1e-9);
        bomb.update(0.6, game);
        assertEquals(0.5, bomb.getFuseProgress(), 1e-9);
        assertFalse(bomb.isDead());
        bomb.update(0.7, game);                           // 1.3 s in total
        assertTrue(bomb.isDead());
        assertEquals(1.0, bomb.getFuseProgress(), 1e-9);
    }
}
