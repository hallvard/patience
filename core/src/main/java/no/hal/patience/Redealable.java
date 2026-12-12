package no.hal.patience;

/** A game where the cards that are left can be dealt again a limited number of times, when the player is stuck. */
public interface Redealable {

    /** The number of times the cards are meant to be dealt again, counting down, and below 0 when there are more than meant. */
    int getRedealsLeft();

    /** Deals the cards again, also when there are no rounds left, since the player may want to finish the game. Returns whether it was done. */
    boolean redeal();
}
