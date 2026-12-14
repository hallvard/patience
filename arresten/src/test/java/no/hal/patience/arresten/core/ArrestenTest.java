package no.hal.patience.arresten.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.hal.patience.Card;
import no.hal.patience.CardKind;
import no.hal.patience.Pile;

public class ArrestenTest {

    private Arresten newGame(boolean upAndDown) {
        Arresten game = new Arresten(upAndDown);
        game.initPiles();
        game.updatePilesOperations();
        return game;
    }

    private static List<Pile> left(Arresten game) {
        return new ArrayList<>(game.getPiles(Arresten.PileKinds.left));
    }

    private static List<Pile> right(Arresten game) {
        return new ArrayList<>(game.getPiles(Arresten.PileKinds.right));
    }

    private static List<Pile> suits(Arresten game) {
        return new ArrayList<>(game.getPiles(Arresten.PileKinds.suits));
    }

    private static void put(Pile pile, CardKind... kinds) {
        pile.setAllCards(java.util.Arrays.stream(kinds).map(Card::new).toList());
    }

    @Test
    public void dealsTheAcesInTheMiddleAndFiveRowsOfTwoStacksAroundThem() {
        Arresten game = newGame(false);
        assertEquals(4, suits(game).size());
        for (Pile suit : suits(game)) {
            assertEquals(1, suit.getCardCount());
            assertEquals(1, suit.getTopCard().getFace());
        }
        int total = 4;
        for (int row = 0; row < 5; row++) {
            assertEquals(5, left(game).get(row).getCardCount());
            assertEquals(row < 3 ? 5 : 4, right(game).get(row).getCardCount());
            total += left(game).get(row).getCardCount() + right(game).get(row).getCardCount();
        }
        assertEquals(52, total);
        assertTrue(game.getPile(Arresten.PileKinds.arrest).isEmpty());
    }

    @Test
    public void aFreeCardGoesOnAnotherFreeCardOneHigherWhateverTheSuit() {
        Arresten game = newGame(false);
        var left = left(game);
        var right = right(game);
        put(left.get(0), CardKind.S3, CardKind.H5);
        put(right.get(0), CardKind.C3, CardKind.D6);
        put(right.get(1), CardKind.C4, CardKind.D8);
        // the five of hearts goes on the six of diamonds, but not on the eight, and not the other way
        assertNotNull(game.findPilesOperation(left.get(0), 1, right.get(0), -1));
        assertNull(game.findPilesOperation(left.get(0), 1, right.get(1), -1));
        assertNull(game.findPilesOperation(right.get(0), 1, left.get(0), -1));
    }

    @Test
    public void inTheEasierVariantACardCanAlsoGoOnACardOneLower() {
        Arresten game = newGame(true);
        var left = left(game);
        var right = right(game);
        put(left.get(0), CardKind.S3, CardKind.H5);
        put(right.get(0), CardKind.C3, CardKind.D6);
        assertNotNull(game.findPilesOperation(left.get(0), 1, right.get(0), -1));
        assertNotNull(game.findPilesOperation(right.get(0), 1, left.get(0), -1));
    }

    @Test
    public void aFreeCardGoesOnTheNextOneUpOfTheSuitPile() {
        Arresten game = newGame(false);
        var left = left(game);
        put(left.get(0), CardKind.S7, CardKind.H2, CardKind.S2);
        var op = game.findPilesOperation(left.get(0), 1);
        assertNotNull(op);
        game.performPilesOperationAndUpdate(op);
        // the two of hearts is next, but only on the ace of hearts, and not the other suit piles
        assertNotNull(game.findPilesOperation(left.get(0), 1));
    }

    @Test
    public void emptyStacksAreRemovedButKeepTheirRow() {
        Arresten game = newGame(false);
        Pile bottom = left(game).get(4);
        put(bottom, CardKind.S2);
        game.performPilesOperationAndUpdate(game.findPilesOperation(bottom, 1));
        assertEquals(4, game.getPiles(Arresten.PileKinds.left).size());
        assertEquals(4, game.rowOf(bottom));
    }

    @Test
    public void anyFreeCardCanGoToTheArrestWhichIsOnlyFreeWhenASideOfTheTopRowIsEmpty() {
        Arresten game = newGame(false);
        var left = left(game);
        var right = right(game);
        Pile arrest = game.getPile(Arresten.PileKinds.arrest);
        put(left.get(0), CardKind.S6);
        put(left.get(1), CardKind.SK, CardKind.H9);
        put(right.get(0), CardKind.D4, CardKind.CK);
        // a tap doesn't move a card to the arrest, but moving it there does
        assertNull(game.findPilesOperation(right.get(0), 1));
        assertNotNull(game.findPilesOperation(right.get(0), 1, arrest, -1));
        game.performPilesOperationAndUpdate(game.findPilesOperation(right.get(0), 1, arrest, -1));
        assertEquals(CardKind.CK, arrest.getTopCard().getCardKind());
        // the arrest is occupied, and the card in it is not free while both sides of the top row have cards
        assertNull(game.findPilesOperation(left.get(1), 1, arrest, -1));
        assertNull(game.findPilesOperation(arrest, 1, left.get(1), -1));
        // when the left side of the top row is empty the card is outermost, and free: it goes on the suit pile or a card one higher
        left.get(0).takeCards(1);
        put(left.get(1), CardKind.DK);
        assertNull(game.findPilesOperation(arrest, 1, left.get(1), -1));
        put(left.get(2), CardKind.HK);
        assertNull(game.findPilesOperation(arrest, 1, left.get(2), -1));
        // a king can't go on anything, so use another game state: a free arrest card one lower than a free card
        put(arrest, CardKind.S9);
        put(left.get(1), CardKind.H10);
        assertNotNull(game.findPilesOperation(arrest, 1, left.get(1), -1));
        // and when the top row has cards on both sides again it is not free
        put(left.get(0), CardKind.S6);
        assertNull(game.findPilesOperation(arrest, 1, left.get(1), -1));
    }

    @Test
    public void doneWhenAllTheSuitPilesAreFull() {
        Arresten game = newGame(false);
        assertNull(game.updatePilesOperations());
        for (Pile stack : left(game)) {
            stack.takeCards(stack.getCardCount());
        }
        for (Pile stack : right(game)) {
            stack.takeCards(stack.getCardCount());
        }
        var suits = suits(game);
        for (int i = 0; i < 4; i++) {
            final int suit = i;
            suits.get(i).clearConstraints();
            suits.get(i).setAllCards(java.util.Arrays.stream(CardKind.values()).skip(13 * suit).limit(13).map(Card::new).toList());
        }
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }
}
