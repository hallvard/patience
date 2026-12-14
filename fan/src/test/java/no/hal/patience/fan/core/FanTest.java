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

    @Test
    public void emptyFansAreRemovedAndComeBackOnRedeal() {
        Fan game = new Fan();
        game.initPiles();
        var changes = new java.util.ArrayList<Enum<Fan.PileKinds>>();
        game.addPilesListener(changes::add);
        Pile fan = game.getPiles(Fan.PileKinds.fans).iterator().next(), suit = game.getPiles(Fan.PileKinds.suits).iterator().next();
        game.performPilesOperation(new no.hal.patience.PilesOperation() {
            public boolean canApply() { return true; }
            public void apply() { suit.getAllCards(); fan.takeCards(4); }
        });
        assertEquals(12, game.getPiles(Fan.PileKinds.fans).size());
        assertFalse(game.getPiles(Fan.PileKinds.fans).contains(fan));
        assertEquals(java.util.List.of(Fan.PileKinds.fans), changes);
        // 48 cards are left, so redealing fills 12 fans
        game.redeal();
        assertEquals(12, game.getPiles(Fan.PileKinds.fans).size());
        // a failing operation leaves the fans as they were
        Pile other = game.getPiles(Fan.PileKinds.fans).iterator().next();
        assertThrows(IllegalStateException.class, () -> game.performPilesOperation(new no.hal.patience.PilesOperation() {
            public boolean canApply() { return true; }
            public void apply() { other.takeCards(4); throw new IllegalStateException(); }
        }));
        assertEquals(12, game.getPiles(Fan.PileKinds.fans).size());
        assertEquals(4, other.getCardCount());
    }

    @Test
    public void aKingOnTopOfAFanGoesToItsBottom() {
        Fan game = new Fan();
        game.initPiles();
        game.updatePilesOperations();
        var fans = new java.util.ArrayList<>(game.getPiles(Fan.PileKinds.fans));
        Pile fan = fans.get(0), other = fans.get(1);
        // the first fan gets a king on top, and the other fan has a king that is not on top
        fan.setAllCards(java.util.List.of(new no.hal.patience.Card(no.hal.patience.CardKind.S5), new no.hal.patience.Card(no.hal.patience.CardKind.HK)));
        other.setAllCards(java.util.List.of(new no.hal.patience.Card(no.hal.patience.CardKind.CK), new no.hal.patience.Card(no.hal.patience.CardKind.C2)));
        // the other fans don't have a queen of hearts on top, which the king could go on
        fans.stream().skip(2).forEach(f -> f.setAllCards(java.util.List.of(new no.hal.patience.Card(no.hal.patience.CardKind.C3))));
        // only at the bottom position, and not in another fan
        assertNull(game.findPilesOperation(fan, 1, fan, -1));
        // a tap on the king doesn't move it anywhere, as there is no fan with a queen of its suit on top
        assertNull(game.findPilesOperation(fan, 1));
        assertNull(game.findPilesOperation(fan, 1, other, 0));
        assertNull(game.findPilesOperation(other, 1, other, 0));
        game.performPilesOperationAndUpdate(game.findPilesOperation(fan, 1, fan, 0));
        assertEquals(13, fan.getAllCards().get(0).getFace());
        assertEquals(5, fan.getTopCard().getFace());
        assertEquals(2, fan.getCardCount());
    }

    @Test
    public void inAnarkistenARedealKeepsThirteenFansWithFewerCardsEach() {
        Fan game = new Fan(Fan.Variant.ANARKISTEN);
        game.initPiles();
        game.updatePilesOperations();
        // 16 cards go to the suit piles, which are the first four cards of the first four fans
        var fans = new java.util.ArrayList<>(game.getPiles(Fan.PileKinds.fans));
        for (int i = 0; i < 4; i++) {
            fans.get(i).takeCards(4);
        }
        assertTrue(game.redeal());
        assertEquals(13, game.getPiles(Fan.PileKinds.fans).size());
        int total = 0;
        for (Pile fan : game.getPiles(Fan.PileKinds.fans)) {
            assertTrue(fan.getCardCount() == 2 || fan.getCardCount() == 3, "" + fan.getCardCount());
            total += fan.getCardCount();
        }
        assertEquals(36, total);
        // with fewer cards than fans, there are fewer fans
        for (Pile fan : new java.util.ArrayList<>(game.getPiles(Fan.PileKinds.fans))) {
            fan.takeCards(fan.getCardCount());
        }
        put(fans.get(0), no.hal.patience.CardKind.S5, no.hal.patience.CardKind.H6);
        game.redeal();
        assertEquals(2, game.getPiles(Fan.PileKinds.fans).size());
    }

    @Test
    public void inAnarkistenThereIsNoKingToBottomRule() {
        Fan game = new Fan(Fan.Variant.ANARKISTEN);
        game.initPiles();
        game.updatePilesOperations();
        var fan = game.getPiles(Fan.PileKinds.fans).iterator().next();
        put(fan, no.hal.patience.CardKind.S5, no.hal.patience.CardKind.HK);
        assertNull(game.findPilesOperation(fan, 1, fan, 0));
    }

    private static void put(Pile pile, no.hal.patience.CardKind... kinds) {
        pile.setAllCards(java.util.Arrays.stream(kinds).map(no.hal.patience.Card::new).toList());
    }
}
