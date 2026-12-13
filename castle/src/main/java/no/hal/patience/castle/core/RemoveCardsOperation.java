package no.hal.patience.castle.core;

import java.util.List;

import no.hal.patience.Pile;
import no.hal.patience.PilesOperation;

/** Moves the top card of each of the piles to the discard pile, and turns the cards in the castle that are no longer covered. */
public class RemoveCardsOperation implements PilesOperation {

    private final Castle castle;
    private final Pile discard;
    private final List<Pile> piles;

    public RemoveCardsOperation(final Castle castle, final Pile discard, final Pile... piles) {
        this.castle = castle;
        this.discard = discard;
        this.piles = List.of(piles);
    }

    @Override
    public boolean canApply() {
        return piles.stream().noneMatch(Pile::isEmpty);
    }

    @Override
    public void apply() {
        for (Pile pile : piles) {
            discard.addCards(pile.takeCards(1));
        }
        castle.revealUncoveredCards();
    }
}
