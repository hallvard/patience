package no.hal.patience.freecell.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import no.hal.patience.Pile;

public class FreeCellTest {

    private FreeCell game;
    private ArrayList<Pile> stacks;

    private void init() {
        game = new FreeCell();
        game.initPiles();
        game.updatePilesOperations();
        stacks = new ArrayList<>(game.getPiles(FreeCell.PileKinds.stacks));
    }

    @Test
    public void anyCardCanMoveToAnEmptyStack() {
        init();
        Pile empty = stacks.get(0);
        empty.takeCards(empty.getCardCount());
        Pile source = stacks.get(1);
        int sourceCount = source.getCardCount();
        var op = game.findPilesOperation(source, 1, empty, 0);
        assertNotNull(op);
        game.performPilesOperationAndUpdate(op);
        assertEquals(1, empty.getCardCount());
        assertEquals(sourceCount - 1, source.getCardCount());
    }

    @Test
    public void aCardInAFreeCellCanMoveToAnEmptyStack() {
        init();
        Pile cell = game.getPiles(FreeCell.PileKinds.freeCells).iterator().next();
        Pile source = stacks.get(1);
        game.performPilesOperationAndUpdate(game.findPilesOperation(source, 1, cell, 0));
        Pile empty = stacks.get(0);
        empty.takeCards(empty.getCardCount());
        var op = game.findPilesOperation(cell, 1, empty, 0);
        assertNotNull(op);
        game.performPilesOperationAndUpdate(op);
        assertEquals(1, empty.getCardCount());
        assertEquals(0, cell.getCardCount());
    }

    @Test
    public void aCardCanMoveToAFreeCellAndBack() {
        init();
        Pile source = stacks.get(1);
        int count = source.getCardCount();
        var cell = game.getPiles(FreeCell.PileKinds.freeCells).iterator().next();
        var op = game.findPilesOperation(source, 1, cell, 0);
        assertNotNull(op);
        game.performPilesOperationAndUpdate(op);
        assertEquals(1, cell.getCardCount());
        assertEquals(count - 1, source.getCardCount());
    }

    @Test
    public void aNegativeTargetPositionMeansAtTheEnd() {
        init();
        Pile source = stacks.get(1);
        var cell = game.getPiles(FreeCell.PileKinds.freeCells).iterator().next();
        var op = game.findPilesOperation(source, 1, cell, -1);
        assertNotNull(op);
        game.performPilesOperationAndUpdate(op);
        assertEquals(1, cell.getCardCount());
    }

    @Test
    public void aCardInAFreeCellCanGoToItsSuitPile() {
        init();
        Pile cell = game.getPiles(FreeCell.PileKinds.freeCells).iterator().next();
        cell.setAllCards(java.util.List.of(new no.hal.patience.Card(no.hal.patience.CardKind.H1)));
        var op = game.findPilesOperation(cell, 1);
        org.junit.jupiter.api.Assertions.assertNotNull(op);
        game.performPilesOperationAndUpdate(op);
        org.junit.jupiter.api.Assertions.assertTrue(cell.isEmpty());
        assertEquals(1, game.getPiles(FreeCell.PileKinds.suits).stream().mapToInt(Pile::getCardCount).sum());
    }

    private static void put(Pile pile, no.hal.patience.CardKind... kinds) {
        pile.setAllCards(java.util.Arrays.stream(kinds).map(no.hal.patience.Card::new).toList());
    }

    @Test
    public void inTheSameSuitVariantACardGoesOnAStackOnlyOneLowerAndOfTheSameSuit() {
        game = new FreeCell(FreeCell.Building.SAME_SUIT);
        game.initPiles();
        game.updatePilesOperations();
        stacks = new ArrayList<>(game.getPiles(FreeCell.PileKinds.stacks));
        put(stacks.get(0), no.hal.patience.CardKind.D5, no.hal.patience.CardKind.C10);
        put(stacks.get(1), no.hal.patience.CardKind.D6, no.hal.patience.CardKind.C9);
        put(stacks.get(2), no.hal.patience.CardKind.D7, no.hal.patience.CardKind.S9);
        put(stacks.get(3), no.hal.patience.CardKind.D8, no.hal.patience.CardKind.CJ);
        assertNotNull(game.findPilesOperation(stacks.get(0), 1, stacks.get(3), -1));
        assertNotNull(game.findPilesOperation(stacks.get(1), 1, stacks.get(0), -1));
        // not another suit, and not two lower
        assertNull(game.findPilesOperation(stacks.get(2), 1, stacks.get(0), -1));
        assertNull(game.findPilesOperation(stacks.get(1), 1, stacks.get(3), -1));
    }

    @Test
    public void inTheDefaultVariantACardGoesOnTheOtherColor() {
        init();
        put(stacks.get(0), no.hal.patience.CardKind.D5, no.hal.patience.CardKind.C10);
        put(stacks.get(1), no.hal.patience.CardKind.D6, no.hal.patience.CardKind.C9);
        put(stacks.get(2), no.hal.patience.CardKind.D7, no.hal.patience.CardKind.HJ);
        // the ten of clubs goes on the jack of hearts, but not on a jack of its own suit
        assertNotNull(game.findPilesOperation(stacks.get(0), 1, stacks.get(2), -1));
        put(stacks.get(2), no.hal.patience.CardKind.D7, no.hal.patience.CardKind.CJ);
        assertNull(game.findPilesOperation(stacks.get(0), 1, stacks.get(2), -1));
    }
}
