package no.hal.patience.romeo.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.hal.patience.Card;
import no.hal.patience.CardKind;
import no.hal.patience.Pile;

public class RomeoTest {

    private Romeo newGame() {
        Romeo game = new Romeo();
        game.initPiles();
        game.updatePilesOperations();
        return game;
    }

    private static List<Pile> piles(Romeo game, Romeo.PileKinds kind) {
        return new ArrayList<>(game.getPiles(kind));
    }

    private static void put(Pile pile, CardKind... kinds) {
        pile.setAllCards(java.util.Arrays.stream(kinds).map(Card::new).toList());
    }

    @Test
    public void dealsFourAcesAndFourKingsEightHelpersAndTheRestInTheDeck() {
        Romeo game = newGame();
        for (Pile pile : piles(game, Romeo.PileKinds.up)) {
            assertEquals(1, pile.getCardCount());
            assertEquals(1, pile.getTopCard().getFace());
        }
        for (Pile pile : piles(game, Romeo.PileKinds.down)) {
            assertEquals(1, pile.getCardCount());
            assertEquals(13, pile.getTopCard().getFace());
        }
        assertEquals(4, piles(game, Romeo.PileKinds.up).stream().map(p -> p.getTopCard().getSuit()).distinct().count());
        assertEquals(8, piles(game, Romeo.PileKinds.helpers).size());
        assertTrue(piles(game, Romeo.PileKinds.helpers).stream().allMatch(p -> p.getCardCount() == 1 && ! p.getTopCard().isFaceDown()));
        Pile deck = game.getPile(Romeo.PileKinds.deck);
        assertEquals(104 - 8 - 8, deck.getCardCount());
        assertTrue(deck.getAllCards().stream().allMatch(Card::isFaceDown));
    }

    @Test
    public void thereAreTwoOfEachCardInTheGame() {
        Romeo game = newGame();
        java.util.Map<CardKind, Integer> counts = new java.util.HashMap<>();
        for (Pile pile : game) {
            for (Card card : pile.getAllCards()) {
                counts.merge(card.getCardKind(), 1, Integer::sum);
            }
        }
        assertEquals(52, counts.size());
        // the aces and kings of the first deck are laid out, and the second deck is not, so these are two of each
        assertTrue(counts.values().stream().allMatch(count -> count == 2));
    }

    @Test
    public void theAcePilesGoUpAndTheKingPilesGoDownInTheSuit() {
        Romeo game = newGame();
        var helpers = piles(game, Romeo.PileKinds.helpers);
        Pile up = piles(game, Romeo.PileKinds.up).stream().filter(p -> p.getTopCard().getSuit() == CardKind.H1.getSuit()).findFirst().get();
        Pile down = piles(game, Romeo.PileKinds.down).stream().filter(p -> p.getTopCard().getSuit() == CardKind.H1.getSuit()).findFirst().get();
        put(helpers.get(0), CardKind.H2);
        put(helpers.get(1), CardKind.HQ);
        put(helpers.get(2), CardKind.S2);
        assertNotNull(game.findPilesOperation(helpers.get(0), 1, up, -1));
        assertNull(game.findPilesOperation(helpers.get(0), 1, down, -1));
        assertNotNull(game.findPilesOperation(helpers.get(1), 1, down, -1));
        assertNull(game.findPilesOperation(helpers.get(1), 1, up, -1));
        assertNull(game.findPilesOperation(helpers.get(2), 1, up, -1));
    }

    @Test
    public void aHelperCardGoesOnAnotherOneUpOrDownInTheSuitAndAnyCardToAnEmptyPlace() {
        Romeo game = newGame();
        var helpers = piles(game, Romeo.PileKinds.helpers);
        put(helpers.get(0), CardKind.D4);
        put(helpers.get(1), CardKind.D5);
        put(helpers.get(2), CardKind.D6);
        put(helpers.get(3), CardKind.S5);
        put(helpers.get(4));
        // up or down, but not another suit, and not two away
        assertNotNull(game.findPilesOperation(helpers.get(1), 1, helpers.get(0), -1));
        assertNotNull(game.findPilesOperation(helpers.get(0), 1, helpers.get(1), -1));
        assertNull(game.findPilesOperation(helpers.get(3), 1, helpers.get(1), -1));
        assertNull(game.findPilesOperation(helpers.get(2), 1, helpers.get(0), -1));
        // an empty place takes any helper card, but not as the move a tap finds
        assertNotNull(game.findPilesOperation(helpers.get(3), 1, helpers.get(4), -1));
        assertNull(game.findPilesOperation(helpers.get(3), 1));
        game.performPilesOperationAndUpdate(game.findPilesOperation(helpers.get(3), 1, helpers.get(4), -1));
        assertEquals(8, game.getPiles(Romeo.PileKinds.helpers).size());
        assertTrue(helpers.get(3).isEmpty());
    }

    @Test
    public void theDeckIsTurnedOntoTheWasteWhichCanFillAnEmptyHelperPlace() {
        Romeo game = newGame();
        Pile deck = game.getPile(Romeo.PileKinds.deck), waste = game.getPile(Romeo.PileKinds.waste);
        var helpers = piles(game, Romeo.PileKinds.helpers);
        game.performPilesOperationAndUpdate(game.findPilesOperation(deck, 1));
        assertEquals(1, waste.getCardCount());
        assertFalse(waste.getTopCard().isFaceDown());
        put(helpers.get(0));
        // tapping the waste puts the card on a suit pile or a helper pile when it fits, otherwise in the empty place
        put(waste, CardKind.C9);
        for (var pile : helpers.subList(1, 8)) {
            put(pile, CardKind.D2);
        }
        game.performPilesOperationAndUpdate(game.findPilesOperation(waste, 1));
        assertTrue(waste.isEmpty());
        assertEquals(CardKind.C9, helpers.get(0).getTopCard().getCardKind());
    }

    @Test
    public void tappingTheEmptyDeckTurnsTheWasteOverToDealAgainInTheSameOrder() {
        Romeo game = newGame();
        Pile deck = game.getPile(Romeo.PileKinds.deck), waste = game.getPile(Romeo.PileKinds.waste);
        put(deck, CardKind.C9, CardKind.C8, CardKind.C7);
        deck.getAllCards().forEach(card -> card.setFaceDown(true));
        assertNull(game.findPilesOperationTo(deck));
        for (int i = 0; i < 3; i++) {
            game.performPilesOperationAndUpdate(game.findPilesOperation(deck, 1));
        }
        assertTrue(deck.isEmpty());
        game.performPilesOperationAndUpdate(game.findPilesOperationTo(deck));
        assertTrue(waste.isEmpty());
        assertEquals(3, deck.getCardCount());
        game.performPilesOperationAndUpdate(game.findPilesOperation(deck, 1));
        assertEquals(CardKind.C7, waste.getTopCard().getCardKind());
    }

    @Test
    public void doneWhenAllEightSuitPilesAreFull() {
        Romeo game = newGame();
        assertNull(game.updatePilesOperations());
        var up = piles(game, Romeo.PileKinds.up);
        var down = piles(game, Romeo.PileKinds.down);
        for (int i = 0; i < 4; i++) {
            final int suit = i;
            up.get(i).clearConstraints();
            up.get(i).setAllCards(java.util.Arrays.stream(CardKind.values()).skip(13 * suit).limit(13).map(Card::new).toList());
            down.get(i).clearConstraints();
            down.get(i).setAllCards(java.util.Arrays.stream(CardKind.values()).skip(13 * suit).limit(13).map(Card::new).toList());
        }
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }
}
