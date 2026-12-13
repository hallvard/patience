package no.hal.patience.allaces.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.hal.patience.Card;
import no.hal.patience.Pile;

public class AllAcesTest {

    @Test
    public void notDoneAfterTheDeal() {
        AllAces game = new AllAces();
        game.initPiles();
        assertNull(game.updatePilesOperations());
    }

    @Test
    public void doneWhenOnlyTheAcesAreLeftOnTheStacks() {
        AllAces game = new AllAces();
        game.initPiles();
        List<Card> all = new ArrayList<>();
        for (Pile pile : game) {
            all.addAll(pile.takeCards(pile.getCardCount()));
        }
        var stacks = new ArrayList<>(game.getPiles(AllAces.PileKinds.stacks));
        var discarded = game.getPile(AllAces.PileKinds.deck2);
        int next = 0;
        for (Card card : all) {
            card.setFaceDown(false);
            if (card.getFace() == 1) {
                stacks.get(next++).addCards(List.of(card));
            } else {
                discarded.addCards(List.of(card));
            }
        }
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }
}
