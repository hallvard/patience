package no.hal.patience.idiot.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class IdiotTest {

    @Test
    public void theWastePileCanBeTurnedOverOntoTheEmptyDeck() {
        Idiot game = new Idiot();
        game.initPiles();
        game.updatePilesOperations();
        var deck = game.getPile(Idiot.PileKinds.deck);
        var waste = game.getPile(Idiot.PileKinds.deck2);
        // deal until the deck is empty
        while (! deck.isEmpty()) {
            var deal = game.findPilesOperation(deck, -1);
            assertNotNull(deal);
            game.performPilesOperationAndUpdate(deal);
        }
        int cards = waste.getCardCount();
        assertTrue(cards > 0);
        var turn = game.findPilesOperationTo(deck);
        assertNotNull(turn);
        game.performPilesOperationAndUpdate(turn);
        assertEquals(cards, deck.getCardCount());
        assertEquals(0, waste.getCardCount());
    }
}
