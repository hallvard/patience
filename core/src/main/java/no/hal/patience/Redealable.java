package no.hal.patience;

/** A game where the cards that are left can be dealt again a limited number of times, when the player is stuck. */
public interface Redealable {

    /** The number of times the cards can still be dealt again. */
    int getRedealsLeft();

    /** Deals the cards again, if that is still allowed. Returns whether it was. */
    boolean redeal();
}
