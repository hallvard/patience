package no.hal.patience.maja.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.hal.patience.Card;
import no.hal.patience.CardKind;
import no.hal.patience.Pile;

public class MajaTest {

    private Maja newGame() {
        Maja game = new Maja();
        game.initPiles();
        game.updatePilesOperations();
        return game;
    }

    private static List<Pile> stacks(Maja game) {
        return new ArrayList<>(game.getPiles(Maja.PileKinds.stacks));
    }

    private static void put(Pile pile, CardKind... kinds) {
        pile.setAllCards(java.util.Arrays.stream(kinds).map(Card::new).toList());
    }

    @Test
    public void dealsTenStacksFaceUpWithTheStaircaseSizes() {
        Maja game = newGame();
        var stacks = stacks(game);
        assertEquals(10, stacks.size());
        int total = 0;
        for (int i = 0; i < stacks.size(); i++) {
            assertEquals(Maja.STACK_SIZES[i], stacks.get(i).getCardCount());
            assertTrue(stacks.get(i).getAllCards().stream().noneMatch(Card::isFaceDown));
            total += stacks.get(i).getCardCount();
        }
        assertEquals(52, total);
    }

    @Test
    public void aFreeAceGoesToAnEmptySuitPileAndTheNextCardUp() {
        Maja game = newGame();
        var stacks = stacks(game);
        put(stacks.get(0), CardKind.D9, CardKind.H1);
        put(stacks.get(1), CardKind.D4, CardKind.H2);
        put(stacks.get(2), CardKind.D5, CardKind.S2);
        game.performPilesOperationAndUpdate(game.findPilesOperation(stacks.get(0), 1));
        assertEquals(1, stacks.get(0).getCardCount());
        // only the two of hearts goes on the ace of hearts, and not the two of spades
        assertNotNull(game.findPilesOperation(stacks.get(1), 1));
        game.performPilesOperationAndUpdate(game.findPilesOperation(stacks.get(1), 1));
        assertEquals(1, stacks.get(1).getCardCount());
        assertNull(game.findPilesOperation(stacks.get(2), 1, game.getPiles(Maja.PileKinds.suits).iterator().next(), -1));
    }

    @Test
    public void aCardGoesOnAStackWhenItIsOneLowerAndOfTheOtherColor() {
        Maja game = newGame();
        var stacks = stacks(game);
        put(stacks.get(0), CardKind.S5, CardKind.H8);
        put(stacks.get(1), CardKind.C7, CardKind.S9);
        put(stacks.get(2), CardKind.C8, CardKind.D9);
        // the eight of hearts goes on the nine of spades, but not on the nine of diamonds
        assertNotNull(game.findPilesOperation(stacks.get(0), 1, stacks.get(1), -1));
        assertNull(game.findPilesOperation(stacks.get(0), 1, stacks.get(2), -1));
        game.performPilesOperationAndUpdate(game.findPilesOperation(stacks.get(0), 1, stacks.get(1), -1));
        assertEquals(1, stacks.get(0).getCardCount());
        assertEquals(CardKind.H8, stacks.get(1).getTopCard().getCardKind());
    }

    @Test
    public void onlyOneCardAtATimeAndAnyCardOnAnEmptyStack() {
        Maja game = newGame();
        var stacks = stacks(game);
        put(stacks.get(0));
        put(stacks.get(1), CardKind.S9, CardKind.H8, CardKind.S7);
        // the empty stack keeps being a stack, and takes any single card
        game.performPilesOperationAndUpdate(game.findPilesOperation(stacks.get(1), 1, stacks.get(0), -1));
        assertEquals(10, game.getPiles(Maja.PileKinds.stacks).size());
        assertEquals(1, stacks.get(0).getCardCount());
        assertEquals(2, stacks.get(1).getCardCount());
        // two cards that are in order can't be moved together
        assertNull(game.findPilesOperation(stacks.get(1), 2, stacks.get(2), -1));
    }

    @Test
    public void doneWhenAllTheSuitsAreFull() {
        Maja game = newGame();
        assertNull(game.updatePilesOperations());
        for (Pile stack : stacks(game)) {
            stack.takeCards(stack.getCardCount());
        }
        // suit piles with 13 cards each
        var suits = new ArrayList<>(game.getPiles(Maja.PileKinds.suits));
        var all = new ArrayList<>(java.util.List.of(CardKind.values()));
        for (int i = 0; i < 4; i++) {
            final int suit = i;
            suits.get(i).clearConstraints();
            suits.get(i).setAllCards(all.subList(13 * suit, 13 * suit + 13).stream().map(Card::new).toList());
        }
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }
}
