package no.hal.patience.nestor.core;

import java.util.List;

import no.hal.patience.Pile;
import no.hal.patience.PilesOperation;

/** Moves the top card of each of the piles to the discard pile. */
public class RemovePairOperation implements PilesOperation {

    private final Pile discard;
    private final List<Pile> piles;

    public RemovePairOperation(final Pile discard, final Pile... piles) {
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
    }
}
