package no.hal.patience.twodownoneup.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import no.hal.patience.Pile;

public class TwoDownOneUpTest {

    @Test
    public void redealGivesStacksOfThreeWithTheTopCardUp() {
        TwoDownOneUp game = new TwoDownOneUp();
        game.initPiles();
        game.updatePilesOperations();
        // take a card out, as when it is played to a suit
        Pile first = game.getPiles(TwoDownOneUp.PileKinds.stacks).iterator().next();
        first.takeCard();
        assertTrue(game.redeal());
        assertTrue(game.redeal());
        assertTrue(game.redeal());
        int cards = 0, tooBig = 0, badFaces = 0;
        for (Pile stack : game.getPiles(TwoDownOneUp.PileKinds.stacks)) {
            cards += stack.getCardCount();
            tooBig += (stack.getCardCount() > 3 ? 1 : 0);
            for (int i = 0; i < stack.getCardCount(); i++) {
                if (stack.getAllCards().get(i).isFaceDown() != (i < stack.getCardCount() - 1)) {
                    badFaces++;
                }
            }
        }
        assertEquals(51, cards);
        assertEquals(0, tooBig);
        assertEquals(0, badFaces);
    }

    @Test
    public void doneWhenAllSuitsAreComplete() {
        TwoDownOneUp game = new TwoDownOneUp();
        game.initPiles();
        assertNull(game.updatePilesOperations());
        var all = new java.util.ArrayList<no.hal.patience.Card>();
        for (Pile stack : game.getPiles(TwoDownOneUp.PileKinds.stacks)) {
            all.addAll(stack.takeCards(stack.getCardCount()));
        }
        all.sort(java.util.Comparator.comparing(no.hal.patience.Card::getFace));
        var suits = new java.util.ArrayList<>(game.getPiles(TwoDownOneUp.PileKinds.suits));
        for (var card : all) {
            card.setFaceDown(false);
            suits.get(card.getSuit().ordinal()).addCards(java.util.List.of(card));
        }
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }
}
