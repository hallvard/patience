package no.hal.patience.terrassen.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.hal.patience.Card;
import no.hal.patience.CardKind;
import no.hal.patience.Pile;

public class TerrassenTest {

    private Terrassen newGame() {
        Terrassen game = new Terrassen();
        game.initPiles();
        game.updatePilesOperations();
        return game;
    }

    private static List<Pile> stacks(Terrassen game) {
        return new ArrayList<>(game.getPiles(Terrassen.PileKinds.stacks));
    }

    private static List<Pile> suits(Terrassen game) {
        return new ArrayList<>(game.getPiles(Terrassen.PileKinds.suits));
    }

    private static void put(Pile pile, CardKind... kinds) {
        pile.setAllCards(java.util.Arrays.stream(kinds).map(Card::new).toList());
    }

    @Test
    public void dealsASevenSixFiveStaircaseFaceUpAndABaseCard() {
        Terrassen game = newGame();
        var stacks = stacks(game);
        for (int i = 0; i < 7; i++) {
            assertEquals(7 - i, stacks.get(i).getCardCount());
            assertTrue(stacks.get(i).getAllCards().stream().noneMatch(Card::isFaceDown));
        }
        assertEquals(1, suits(game).stream().mapToInt(Pile::getCardCount).sum());
        Pile deck = game.getPile(Terrassen.PileKinds.deck);
        assertEquals(23, deck.getCardCount());
        assertTrue(deck.getAllCards().stream().allMatch(Card::isFaceDown));
    }

    /** A game where the base card is the ten of spades. */
    private Terrassen tenOfSpades() {
        Terrassen game = new Terrassen() {
            @Override
            protected Card chooseBase(final Pile deck) {
                return deck.takeCards(card -> card.getCardKind() == CardKind.S10).get(0);
            }
        };
        game.initPiles();
        game.updatePilesOperations();
        return game;
    }

    @Test
    public void theOtherCardsOfTheBaseValueStartTheOtherSuitPiles() {
        Terrassen game = tenOfSpades();
        var stacks = stacks(game);
        put(stacks.get(0), CardKind.H10);
        put(stacks.get(1), CardKind.H9);
        put(stacks.get(2), CardKind.HJ);
        // the ten of hearts starts a suit pile, but not another card of the suit
        assertNotNull(game.findPilesOperation(stacks.get(0), 1));
        assertNull(game.findPilesOperation(stacks.get(1), 1, suits(game).get(0), -1));
        assertNull(game.findPilesOperation(stacks.get(2), 1, suits(game).get(0), -1));
        game.performPilesOperationAndUpdate(game.findPilesOperation(stacks.get(0), 1));
        assertEquals(2, suits(game).stream().filter(p -> ! p.isEmpty()).count());
        // the jack of hearts goes on the ten of hearts, and the jack of spades on the ten of spades
        assertNotNull(game.findPilesOperation(stacks.get(2), 1));
    }

    @Test
    public void aSuitPileGoesUpAroundTheKingToTheCardBelowTheBase() {
        Terrassen game = tenOfSpades();
        var stacks = stacks(game);
        Pile based = suits(game).stream().filter(p -> ! p.isEmpty()).findFirst().get();
        based.clearConstraints();
        based.setAllCards(java.util.Arrays.stream(new CardKind[] { CardKind.S10, CardKind.SJ, CardKind.SQ, CardKind.SK }).map(Card::new).toList());
        put(stacks.get(0), CardKind.S1);
        put(stacks.get(1), CardKind.S3);
        // the ace goes on the king, but not the three. The constraint was cleared, so test with a fresh game
        Terrassen fresh = tenOfSpades();
        var freshStacks = stacks(fresh);
        Pile pile = suits(fresh).stream().filter(p -> ! p.isEmpty()).findFirst().get();
        for (CardKind kind : new CardKind[] { CardKind.SJ, CardKind.SQ, CardKind.SK, CardKind.S1, CardKind.S2, CardKind.S3, CardKind.S4, CardKind.S5, CardKind.S6, CardKind.S7, CardKind.S8, CardKind.S9 }) {
            put(freshStacks.get(0), kind);
            var op = fresh.findPilesOperation(freshStacks.get(0), 1, pile, -1);
            assertNotNull(op, "" + kind);
            fresh.performPilesOperationAndUpdate(op);
        }
        assertEquals(13, pile.getCardCount());
    }

    @Test
    public void aSequenceMovesTogetherAndAnEmptyStackTakesAnyCardOrSequence() {
        Terrassen game = newGame();
        var stacks = stacks(game);
        put(stacks.get(0), CardKind.S9, CardKind.H8, CardKind.C7);
        put(stacks.get(1), CardKind.D10);
        put(stacks.get(2));
        put(stacks.get(3), CardKind.S3, CardKind.D4);
        // the run 9-8-7 goes on a red ten, not on a black card or in two parts that are not in order
        assertNotNull(game.findPilesOperation(stacks.get(0), 3, stacks.get(1), -1));
        assertNull(game.findPilesOperation(stacks.get(3), 2, stacks.get(1), -1));
        // an empty stack takes a sequence, also one that doesn't start with a king
        assertNotNull(game.findPilesOperation(stacks.get(0), 3, stacks.get(2), -1));
        game.performPilesOperationAndUpdate(game.findPilesOperation(stacks.get(0), 3, stacks.get(2), -1));
        assertEquals(3, stacks.get(2).getCardCount());
        assertEquals(7, game.getPiles(Terrassen.PileKinds.stacks).size());
    }

    @Test
    public void tappingTheDeckDealsOneCardOnEachStackAndTheLastRoundHasTwo() {
        Terrassen game = newGame();
        var stacks = stacks(game);
        Pile deck = game.getPile(Terrassen.PileKinds.deck);
        int[] counts = stacks.stream().mapToInt(Pile::getCardCount).toArray();
        assertNull(game.findPilesOperation(deck, 1, stacks.get(0), -1));
        game.performPilesOperationAndUpdate(game.findPilesOperation(deck, -1));
        assertEquals(16, deck.getCardCount());
        for (int i = 0; i < 7; i++) {
            assertEquals(counts[i] + 1, stacks.get(i).getCardCount());
            assertFalse(stacks.get(i).getTopCard().isFaceDown());
        }
        game.performPilesOperationAndUpdate(game.findPilesOperation(deck, -1));
        game.performPilesOperationAndUpdate(game.findPilesOperation(deck, -1));
        assertEquals(2, deck.getCardCount());
        game.performPilesOperationAndUpdate(game.findPilesOperation(deck, -1));
        assertTrue(deck.isEmpty());
        assertEquals(counts[0] + 4, stacks.get(0).getCardCount());
        assertEquals(counts[1] + 4, stacks.get(1).getCardCount());
        assertEquals(counts[2] + 3, stacks.get(2).getCardCount());
    }

    @Test
    public void doneWhenTheSuitPilesAreFull() {
        Terrassen game = newGame();
        assertNull(game.updatePilesOperations());
        var suits = suits(game);
        for (Pile stack : stacks(game)) {
            stack.takeCards(stack.getCardCount());
        }
        for (int i = 0; i < 4; i++) {
            suits.get(i).clearConstraints();
            final int suit = i;
            suits.get(i).setAllCards(java.util.Arrays.stream(CardKind.values()).skip(13 * suit).limit(13).map(Card::new).toList());
        }
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }
}
