package pvz.model;

/** Anything that deals damage repeatedly (defenders shooting, aliens biting). */
public interface Attacker {
    int getDamage();
    double getAttackInterval();
}
