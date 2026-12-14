package no.hal.patience.nestor.fx;

import static no.hal.patience.fx.Views.*;

import javafx.scene.Parent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;
import no.hal.patience.fx.PilesView;
import no.hal.patience.nestor.core.Nestor;

public class NestorApp extends PatienceApp {

    private static final int PER_LINE = 4;
    private static final double WIDTH = PER_LINE * CARD_WIDTH + (PER_LINE - 1) * SPACING;
    private static final double STACK_OFFSET = 30;

    @Override
    public Parent createContent() {
        // the columns are stacks, where the lowest card is the one that is free. They wrap, and are gone when empty
        PilesView stacks = piles("stacks", SPACING, offset(0, STACK_OFFSET), offset(0, STACK_OFFSET));
        stacks.setWrapWidth(WIDTH);
        PileView deck = pile("deck", offset(0, 0), null);
        PileView waste = pile("waste", null, offset(0, 0));
        // the removed cards are not shown
        PileView discard = pile("discard", null, null);
        discard.setVisible(false);
        discard.setManaged(false);
        HBox bottom = new HBox(SPACING, deck, waste);
        VBox root = new VBox(SPACING, stacks, bottom, discard);

        new PatienceController<>(root, Nestor::new);
        final int lines = (Nestor.COLUMNS + PER_LINE - 1) / PER_LINE;
        return new FitPane(root, WIDTH, lines * (CARD_HEIGHT + (Nestor.ROWS - 1) * STACK_OFFSET) + (lines - 1) * SPACING + SPACING + CARD_HEIGHT);
    }

    public static void main(final String[] args) {
        launch(NestorApp.class, args);
    }
}
