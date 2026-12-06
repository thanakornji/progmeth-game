package pvz.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests the interfaces: Updatable, Damageable, Attacker, Producer and GameListener. */
class InterfaceTest {

    @Test
    void damageableHasADefaultIsDeadMethod() {
        Damageable thing = new ScoutAlien(0);
        assertFalse(thing.isDead());
        thing.takeDamage(100);
        assertTrue(thing.isDead());
    }

    @Test
    void robotsAndAliensAreBothDamageable() {
        Damageable[] things = { new ScoutAlien(0), new LaserTurret(0, 0), new ShieldWall(0, 0) };
        for (Damageable thing : things) {
            int before = thing.getHealth();
            thing.takeDamage(10);
            assertEquals(before - 10, thing.getHealth());
            assertTrue(thing.getMaxHealth() >= before);
        }
    }

    @Test
    void attackersHaveDamageAndAnInterval() {
        Attacker[] attackers = { new ScoutAlien(0), new LaserTurret(0, 0), new CryoBot(0, 0) };
        int[] damage = { 20, 20, 10 };
        double[] interval = { 1.0, 1.4, 1.4 };
        for (int i = 0; i < attackers.length; i++) {
            assertEquals(damage[i], attackers[i].getDamage());
            assertEquals(interval[i], attackers[i].getAttackInterval(), 1e-9);
        }
    }

    @Test
    void solarPanelIsAProducer() {
        Producer producer = new SolarPanel(0, 0);
        assertEquals(25, producer.getEnergyAmount());
        assertEquals(7.0, producer.getProduceInterval(), 1e-9);
    }

    @Test
    void everythingOnTheFieldCanBeUpdatedThroughUpdatable() {
        Game game = new Game(false);
        Updatable[] things = { new LaserTurret(0, 0), new SolarPanel(1, 0), new ShieldWall(2, 0),
                               new CryoBot(3, 0), new BombBot(4, 0), new ScoutAlien(1), new Bolt(1.0, 0, 20) };
        for (Updatable thing : things) {
            thing.update(0.1, game); // must work for every kind of object
        }
        Bolt bolt = (Bolt) things[6];
        assertEquals(1.5, bolt.getX(), 1e-9); // the bolt really moved
    }

    @Test
    void defaultListenerMethodsDoNothing() {
        GameListener quiet = new GameListener() { };
        Defender d = new ShieldWall(0, 0);
        Alien a = new ScoutAlien(0);
        quiet.onDefenderPlaced(d);
        quiet.onBoltFired(new Bolt(0, 0, 1));
        quiet.onAlienHit(a);
        quiet.onAlienDied(a);
        quiet.onExplosion(d);
        quiet.onGameEnded(Game.State.WON);
        assertEquals(400, d.getHealth()); // nothing happened to anything
    }
}
