package no.hal.patience.terrassen.fx;

import static no.hal.patience.fx.Views.*;

import javafx.scene.Parent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;
import no.hal.patience.fx.PilesView;
import no.hal.patience.terrassen.core.Terrassen;

public class TerrassenApp extends PatienceApp {

    @Override
    public Parent createContent() {
        // the deck is above the first stack, and the suit piles above the others
        PileView deck = pile("deck", offset(0, 0), null);
        PilesView suits = piles("suits", SPACING, offset(1, 0), offset(1, 0));
        HBox top = new HBox(SPACING, deck, suits);
        PilesView stacks = piles("stacks", SPACING, null, offset(0, 40));
        VBox root = new VBox(SPACING, top, stacks);

        new PatienceController<>(root, Terrassen::new);
        return new FitPane(root, 7 * CARD_WIDTH + 6 * SPACING, 2 * CARD_HEIGHT + SPACING + 11 * 40);
    }

    public static void main(final String[] args) {
        launch(TerrassenApp.class, args);
    }
}
