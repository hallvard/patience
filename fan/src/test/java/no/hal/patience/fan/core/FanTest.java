package no.hal.patience.fan.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import no.hal.patience.Pile;

public class FanTest {

    @Test
    public void dealsFansOfFourWithAllCardsUp() {
        Fan game = new Fan();
        game.initPiles();
        var fans = game.getPiles(Fan.PileKinds.fans);
        assertEquals(13, fans.size());
        for (Pile fan : fans) {
            assertEquals(4, fan.getCardCount());
            assertTrue(fan.getAllCards().stream().noneMatch(card -> card.isFaceDown()));
        }
    }

    @Test
    public void redealGivesFansOfFour() {
        Fan game = new Fan();
        game.initPiles();
        game.updatePilesOperations();
        // take a card out, as when it is played to a suit
        game.getPiles(Fan.PileKinds.fans).iterator().next().takeCard();
        assertTrue(game.redeal());
        assertEquals(2 - 1, game.getRedealsLeft());
        assertTrue(game.redeal());
        assertTrue(game.redeal());
        assertEquals(-1, game.getRedealsLeft());
        int cards = 0, tooBig = 0;
        for (Pile fan : game.getPiles(Fan.PileKinds.fans)) {
            cards += fan.getCardCount();
            tooBig += (fan.getCardCount() > 4 ? 1 : 0);
            assertTrue(fan.getAllCards().stream().noneMatch(card -> card.isFaceDown()));
        }
        assertEquals(51, cards);
        assertEquals(0, tooBig);
    }

    @Test
    public void doneWhenAllSuitsAreComplete() {
        Fan game = new Fan();
        game.initPiles();
        assertNull(game.updatePilesOperations());
        var all = new java.util.ArrayList<no.hal.patience.Card>();
        for (Pile fan : game.getPiles(Fan.PileKinds.fans)) {
            all.addAll(fan.takeCards(fan.getCardCount()));
        }
        all.sort(java.util.Comparator.comparing(no.hal.patience.Card::getFace));
        var suits = new java.util.ArrayList<>(game.getPiles(Fan.PileKinds.suits));
        for (var card : all) {
            card.setFaceDown(false);
            suits.get(card.getSuit().ordinal()).addCards(java.util.List.of(card));
        }
        assertEquals(Boolean.TRUE, game.updatePilesOperations());
    }
}
