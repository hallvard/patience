package no.hal.patience.castle.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.hal.patience.Card;
import no.hal.patience.Pile;

public class CastleTest {

    private static Castle newGame() {
        Castle game = new Castle();
        game.initPiles();
        game.updatePilesOperations();
        return game;
    }

    private static List<Pile> castle(Castle game) {
        return new ArrayList<>(game.getPiles(Castle.PileKinds.castle));
    }

    private static void put(Pile pile, String card, boolean faceDown) {
        Card c = Card.cards(card).get(0);
        c.setFaceDown(faceDown);
        pile.setAllCards(List.of(c));
    }

    @Test
    public void onlyTheBottomRowStartsFaceUp() {
        Castle game = newGame();
        var castle = castle(game);
        assertEquals(28, castle.size());
        assertEquals(24, game.getPile(Castle.PileKinds.deck).getCardCount());
        for (int row = 0; row < Castle.ROWS; row++) {
            for (int col = 0; col <= row; col++) {
                assertEquals(row < Castle.ROWS - 1, castle.get(Castle.index(row, col)).getTopCard().isFaceDown());
            }
        }
    }

    @Test
    public void twoCardsThatAddUpTo13AreRemovedAndTheCardsAboveTheyCoverAreTurned() {
        Castle game = newGame();
        var castle = castle(game);
        Pile left = castle.get(Castle.index(6, 0)), right = castle.get(Castle.index(6, 1)), above = castle.get(Castle.index(5, 0));
        put(left, "H6", false);
        put(right, "S7", false);
        assertTrue(above.getTopCard().isFaceDown());
        put(castle.get(Castle.index(6, 2)), "S2", false);
        assertNull(game.findPilesOperation(left, 1, castle.get(Castle.index(6, 2)), -1));
        var op = game.findPilesOperation(left, 1, right, -1);
        assertNotNull(op);
        game.performPilesOperationAndUpdate(op);
        assertTrue(left.isEmpty());
        assertTrue(right.isEmpty());
        assertEquals(2, game.getPile(Castle.PileKinds.discard).getCardCount());
        assertFalse(above.getTopCard().isFaceDown());
    }

    @Test
    public void aCoveredCardStaysTurnedWhenOnlyOneOfTheCardsCoveringItIsRemoved() {
        Castle game = newGame();
        var castle = castle(game);
        Pile left = castle.get(Castle.index(6, 0)), right = castle.get(Castle.index(6, 1)), above = castle.get(Castle.index(5, 0));
        put(left, "HK", false);
        game.performPilesOperationAndUpdate(game.findPilesOperation(left, 1));
        assertTrue(left.isEmpty());
        assertTrue(above.getTopCard().isFaceDown());
        assertFalse(right.isEmpty());
    }

    @Test
    public void aCoveredCardCanNotBeCombined() {
        Castle game = newGame();
        var castle = castle(game);
        Pile covered = castle.get(Castle.index(5, 0));
        put(covered, "H6", true);
        put(castle.get(Castle.index(6, 3)), "S7", false);
        assertNull(game.findPilesOperation(castle.get(Castle.index(6, 3)), 1, covered, -1));
        assertNull(game.findPilesOperation(covered, 1, castle.get(Castle.index(6, 3)), -1));
    }

    @Test
    public void theTopCardOfTheWasteCanBeCombinedWithTheCastle() {
        Castle game = newGame();
        var castle = castle(game);
        Pile bottom = castle.get(Castle.index(6, 4));
        put(bottom, "D5", false);
        Pile deck = game.getPile(Castle.PileKinds.deck), waste = game.getPile(Castle.PileKinds.waste);
        game.performPilesOperationAndUpdate(game.findPilesOperation(deck, 1));
        assertEquals(1, waste.getCardCount());
        assertFalse(waste.getTopCard().isFaceDown());
        waste.setAllCards(Card.cards("C8").stream().peek(c -> c.setFaceDown(false)).toList());
        var op = game.findPilesOperation(waste, 1, bottom, -1);
        assertNotNull(op);
        game.performPilesOperationAndUpdate(op);
        assertTrue(waste.isEmpty());
        assertTrue(bottom.isEmpty());
    }

    @Test
    public void doneWhenTheCastleIsGone() {
        Castle game = newGame();
        assertNull(game.updatePilesOperations());
        Pile discard = game.getPile(Castle.PileKinds.discard);
        for (Pile pile : castle(game)) {
            discard.addCards(pile.takeCards(pile.getCardCount()));
        }
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }

    @Test
    public void redealPutsTheWasteBelowTheDeckInTheSameOrder() {
        Castle game = newGame();
        Pile deck = game.getPile(Castle.PileKinds.deck), waste = game.getPile(Castle.PileKinds.waste);
        var original = deck.getAllCards();
        for (int i = 0; i < 5; i++) {
            game.performPilesOperationAndUpdate(game.findPilesOperation(deck, 1));
        }
        assertEquals(5, waste.getCardCount());
        assertEquals(0, game.getRedealsLeft());
        assertTrue(game.redeal());
        assertEquals(-1, game.getRedealsLeft());
        assertTrue(waste.isEmpty());
        // the dealt cards are below the others, and are dealt again after them, in the order they were dealt
        var expected = new ArrayList<>(original.subList(original.size() - 5, original.size()));
        expected.addAll(original.subList(0, original.size() - 5));
        assertEquals(expected, deck.getAllCards());
        assertTrue(deck.getAllCards().stream().allMatch(Card::isFaceDown));
    }
}
