package no.hal.patience.nestor.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.hal.patience.Card;
import no.hal.patience.CardKind;
import no.hal.patience.Pile;

public class NestorTest {

    private Nestor newGame() {
        Nestor game = new Nestor();
        game.initPiles();
        game.updatePilesOperations();
        return game;
    }

    private static List<Pile> stacks(Nestor game) {
        return new ArrayList<>(game.getPiles(Nestor.PileKinds.stacks));
    }

    private static void put(Pile pile, CardKind... kinds) {
        pile.setAllCards(java.util.Arrays.stream(kinds).map(Card::new).toList());
    }

    @Test
    public void dealsEightColumnsOfSixWithDifferentValuesAllFaceUp() {
        for (int i = 0; i < 50; i++) {
            Nestor game = newGame();
            assertEquals(8, stacks(game).size());
            for (Pile stack : stacks(game)) {
                assertEquals(6, stack.getCardCount());
                assertEquals(6, new HashSet<>(stack.getAllCards().stream().map(Card::getFace).toList()).size());
                assertTrue(stack.getAllCards().stream().noneMatch(Card::isFaceDown));
            }
            Pile deck = game.getPile(Nestor.PileKinds.deck);
            assertEquals(4, deck.getCardCount());
            assertTrue(deck.getAllCards().stream().allMatch(Card::isFaceDown));
        }
    }

    @Test
    public void twoFreeCardsOfTheSameValueAreRemoved() {
        Nestor game = newGame();
        var stacks = stacks(game);
        put(stacks.get(0), CardKind.S3, CardKind.H8);
        put(stacks.get(1), CardKind.C4, CardKind.D8);
        put(stacks.get(2), CardKind.C5, CardKind.S9);
        assertNotNull(game.findPilesOperation(stacks.get(0), 1, stacks.get(1), -1));
        assertNull(game.findPilesOperation(stacks.get(0), 1, stacks.get(2), -1));
        game.performPilesOperationAndUpdate(game.findPilesOperation(stacks.get(0), 1, stacks.get(1), -1));
        assertEquals(1, stacks.get(0).getCardCount());
        assertEquals(CardKind.S3, stacks.get(0).getTopCard().getCardKind());
        assertEquals(2, game.getPile(Nestor.PileKinds.discard).getCardCount());
    }

    @Test
    public void aTapPairsAFreeCardWithAnotherOfTheSameValue() {
        Nestor game = newGame();
        var stacks = stacks(game);
        put(stacks.get(0), CardKind.S3, CardKind.H8);
        put(stacks.get(1), CardKind.C4, CardKind.D8);
        assertNotNull(game.findPilesOperation(stacks.get(0), 1));
    }

    @Test
    public void emptyColumnsAreRemoved() {
        Nestor game = newGame();
        var stacks = stacks(game);
        put(stacks.get(0), CardKind.H8);
        put(stacks.get(1), CardKind.D8);
        game.performPilesOperationAndUpdate(game.findPilesOperation(stacks.get(0), 1, stacks.get(1), -1));
        assertEquals(6, game.getPiles(Nestor.PileKinds.stacks).size());
    }

    @Test
    public void theReserveCardIsTurnedAndCanBePaired() {
        Nestor game = newGame();
        var stacks = stacks(game);
        Pile deck = game.getPile(Nestor.PileKinds.deck), waste = game.getPile(Nestor.PileKinds.waste);
        put(deck, CardKind.S2, CardKind.C7);
        deck.getAllCards().forEach(card -> card.setFaceDown(true));
        put(stacks.get(0), CardKind.S3, CardKind.H7);
        game.performPilesOperationAndUpdate(game.findPilesOperation(deck, 1));
        assertEquals(1, waste.getCardCount());
        assertFalse(waste.getTopCard().isFaceDown());
        game.performPilesOperationAndUpdate(game.findPilesOperation(waste, 1, stacks.get(0), -1));
        assertTrue(waste.isEmpty());
        assertEquals(1, stacks.get(0).getCardCount());
    }

    @Test
    public void tappingTheEmptyDeckTurnsTheWasteOverInTheSameOrder() {
        Nestor game = newGame();
        Pile deck = game.getPile(Nestor.PileKinds.deck), waste = game.getPile(Nestor.PileKinds.waste);
        var original = deck.getAllCards();
        assertNull(game.findPilesOperationTo(deck));
        while (! deck.isEmpty()) {
            game.performPilesOperationAndUpdate(game.findPilesOperation(deck, 1));
        }
        game.performPilesOperationAndUpdate(game.findPilesOperationTo(deck));
        assertTrue(waste.isEmpty());
        assertEquals(original, deck.getAllCards());
        assertTrue(deck.getAllCards().stream().allMatch(Card::isFaceDown));
    }

    @Test
    public void doneWhenAllTheCardsAreGone() {
        Nestor game = newGame();
        assertNull(game.updatePilesOperations());
        Pile discard = game.getPile(Nestor.PileKinds.discard);
        for (Pile stack : stacks(game)) {
            discard.addCards(stack.takeCards(stack.getCardCount()));
        }
        game.getPiles(Nestor.PileKinds.stacks).clear();
        assertNull(game.updatePilesOperations());
        Pile deck = game.getPile(Nestor.PileKinds.deck);
        discard.addCards(deck.takeCards(deck.getCardCount()));
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }
}
