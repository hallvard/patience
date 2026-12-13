package no.hal.patience.castle.fx;

import static no.hal.patience.fx.Views.*;

import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import no.hal.patience.castle.core.Castle;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;
import no.hal.patience.fx.PilesView;

public class CastleApp extends PatienceApp {

    private static final double PITCH = CARD_WIDTH + SPACING;
    private static final double WIDTH = 6 * PITCH + CARD_WIDTH, HEIGHT = 6 * (CARD_HEIGHT / 2) + CARD_HEIGHT;

    /**
     * The piles of the castle, row by row, in a triangle: each row is half a card to the left of and half a card below the one above,
     * so it covers it. A pile without cards is not shown, and can't be pressed.
     */
    private static class CastleView extends PilesView {

        @Override
        protected void layoutChildren() {
            super.layoutChildren();
            int num = 0;
            for (var child : getChildren()) {
                if (child instanceof PileView pile) {
                    int row = 0;
                    while ((row + 1) * (row + 2) / 2 <= num) {
                        row++;
                    }
                    final int col = num - Castle.index(row, 0);
                    pile.relocate((Castle.ROWS - 1 - row) * PITCH / 2 + col * PITCH, row * CARD_HEIGHT / 2);
                    pile.setVisible(! pile.getPile().isEmpty());
                    if (pile.getProperties().putIfAbsent("castleListener", true) == null) {
                        // an emptied pile is hidden at once, so its empty slot doesn't cover the card that is revealed
                        pile.getCards().addListener((javafx.collections.ListChangeListener<Object>) c -> pile.setVisible(! pile.getPile().isEmpty()));
                    }
                    num++;
                }
            }
        }

        @Override
        protected double computePrefWidth(final double height) {
            return WIDTH;
        }

        @Override
        protected double computePrefHeight(final double width) {
            return HEIGHT;
        }
    }

    @Override
    public Parent createContent() {
        CastleView castle = new CastleView();
        castle.setId("castleView");
        castle.setPilesFaceDownOffset(offset(0, 0));
        castle.setPilesFaceUpOffset(offset(0, 0));
        // the deck and the waste are in the empty corners above the sides of the castle
        PileView deck = pile("deck", offset(0, 0), null);
        PileView waste = pile("waste", null, offset(0, 0));
        waste.setLayoutX(WIDTH - CARD_WIDTH);
        // the discarded cards are not shown
        PileView discard = pile("discard", null, null);
        discard.setVisible(false);
        discard.setManaged(false);
        // the castle is in front of the deck and the waste, but they don't overlap it
        Pane root = new Pane(castle, deck, waste, discard);

        new PatienceController<>(root, Castle::new);
        return new FitPane(root, WIDTH, HEIGHT);
    }

    public static void main(final String[] args) {
        launch(CastleApp.class, args);
    }
}
