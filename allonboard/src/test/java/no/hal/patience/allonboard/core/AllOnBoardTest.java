package no.hal.patience.allonboard.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.hal.patience.Card;
import no.hal.patience.Pile;

public class AllOnBoardTest {

    private static List<Card> allCards(AllOnBoard game) {
        List<Card> cards = new ArrayList<>();
        for (Pile pile : game.getPiles(AllOnBoard.PileKinds.slots)) {
            cards.addAll(pile.getAllCards());
        }
        return cards;
    }

    @Test
    public void redealKeepsAllCardsAndTheCountGoesBelowZero() {
        for (int n = 0; n < 50; n++) {
            AllOnBoard game = new AllOnBoard();
            game.initPiles();
            game.updatePilesOperations();
            assertEquals(2, game.getRedealsLeft());
            assertTrue(game.redeal());
            assertTrue(game.redeal());
            assertTrue(game.redeal());
            assertEquals(-1, game.getRedealsLeft());
            assertEquals(52, allCards(game).stream().distinct().count());
        }
    }

    @Test
    public void redealLeavesOneGapInEachRowAfterTheOrderedCards() {
        AllOnBoard game = new AllOnBoard();
        game.initPiles();
        game.updatePilesOperations();
        game.redeal();
        var slots = new ArrayList<>(game.getPiles(AllOnBoard.PileKinds.slots));
        // piles are in column order, four rows to each column
        for (int row = 0; row < 4; row++) {
            int empty = 0;
            for (int col = 0; col < 14; col++) {
                if (slots.get(col * 4 + row).isEmpty()) {
                    empty++;
                }
            }
            assertEquals(1, empty);
        }
    }

    @Test
    public void notDoneAfterTheDeal() {
        AllOnBoard game = new AllOnBoard();
        game.initPiles();
        assertNull(game.updatePilesOperations());
    }

    @Test
    public void doneWhenEveryRowIsInOrder() {
        AllOnBoard game = new AllOnBoard();
        game.initPiles();
        // put all cards in order, which leaves the last slot of each row empty
        var all = allCards(game);
        var slots = new ArrayList<>(game.getPiles(AllOnBoard.PileKinds.slots));
        for (Pile pile : slots) {
            pile.clearConstraints();
        }
        for (Pile pile : slots) {
            pile.takeCards(pile.getCardCount());
        }
        for (Card card : all) {
            Pile pile = slots.get((card.getFace() - 1) * 4 + card.getSuit().ordinal());
            pile.addCards(List.of(card));
        }
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }
}
