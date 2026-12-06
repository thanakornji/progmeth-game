package pvz.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests the robot cards: price, recharge time and the factory method. */
class DefenderTypeTest {

    @Test
    void thereAreFiveRobotCards() {
        assertEquals(5, DefenderType.values().length);
    }

    @Test
    void costAndCooldownOfEachCard() {
        DefenderType[] types = { DefenderType.LASER, DefenderType.SOLAR, DefenderType.SHIELD,
                                 DefenderType.CRYO, DefenderType.BOMB };
        int[] cost = { 100, 50, 50, 150, 125 };
        double[] cooldown = { 5.0, 5.0, 15.0, 7.0, 20.0 };
        for (int i = 0; i < types.length; i++) {
            assertEquals(cost[i], types[i].getCost());
            assertEquals(cooldown[i], types[i].getCooldown(), 1e-9);
        }
    }

    @Test
    void createBuildsTheRightKindOfRobotOnTheRightTile() {
        assertTrue(DefenderType.LASER.create(1, 2) instanceof LaserTurret);
        assertTrue(DefenderType.SOLAR.create(1, 2) instanceof SolarPanel);
        assertTrue(DefenderType.SHIELD.create(1, 2) instanceof ShieldWall);
        assertTrue(DefenderType.CRYO.create(1, 2) instanceof CryoBot);
        assertTrue(DefenderType.BOMB.create(1, 2) instanceof BombBot);
        Defender d = DefenderType.CRYO.create(4, 3);
        assertEquals(4, d.getCol());
        assertEquals(3, d.getRow());
    }

    @Test
    void displayNameMatchesTheNameOfTheRobotItCreates() {
        // the view uses this name to pick the sprite, so the two must agree
        for (DefenderType type : DefenderType.values()) {
            assertEquals(type.getDisplayName(), type.create(0, 0).getName());
        }
    }

    @Test
    void everyCardCanBePlacedWhenThereIsEnoughEnergy() {
        for (DefenderType type : DefenderType.values()) {
            Game game = new Game(false);
            game.addEnergy(1000);
            assertTrue(game.placeDefender(type, 0, 0));
            assertEquals(1150 - type.getCost(), game.getEnergy());
        }
    }

    @Test
    void allRobotsCanBeUpdatedTheSameWay() {
        // polymorphism: the same call works for every kind of robot
        Game game = new Game(false);
        for (DefenderType type : DefenderType.values()) {
            Defender d = type.create(0, 0);
            d.update(0.1, game);
            assertFalse(d.isDead());
        }
    }
}
