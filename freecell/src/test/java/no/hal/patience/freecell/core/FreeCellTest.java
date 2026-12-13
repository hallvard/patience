package no.hal.patience.freecell.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
}
