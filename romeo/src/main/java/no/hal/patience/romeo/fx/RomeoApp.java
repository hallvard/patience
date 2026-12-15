package no.hal.patience.romeo.fx;

import static no.hal.patience.fx.Views.*;

import javafx.scene.Parent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;
import no.hal.patience.fx.PilesView;
import no.hal.patience.romeo.core.Romeo;

public class RomeoApp extends PatienceApp {

    private static final int COLUMNS = 8;
    private static final double WIDTH = COLUMNS * CARD_WIDTH + (COLUMNS - 1) * SPACING;

    @Override
    public Parent createContent() {
        // a row of eight suit piles (aces up, kings down), with the eight helper stacks growing downwards below
        PilesView up = piles("up", SPACING, offset(1, 0), offset(1, 0));
        PilesView down = piles("down", SPACING, offset(1, 0), offset(1, 0));
        PilesView helpers = piles("helpers", SPACING, offset(0, 40), offset(0, 40));
        PileView deck = pile("deck", offset(0.25, 0.25), null);
        PileView waste = pile("waste", null, offset(25, 0));
        waste.setMaxFannedCards(5);
        VBox root = new VBox(SPACING, new HBox(SPACING, deck, waste), new HBox(SPACING, up, down), helpers);

        new PatienceController<>(root, Romeo::new);
        return new FitPane(root, WIDTH, 3 * CARD_HEIGHT + 2 * SPACING);
    }

    public static void main(final String[] args) {
        launch(RomeoApp.class, args);
    }
}
