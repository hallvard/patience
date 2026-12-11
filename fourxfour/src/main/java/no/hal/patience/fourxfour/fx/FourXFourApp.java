package no.hal.patience.fourxfour.fx;

import static no.hal.patience.fx.Views.*;

import javafx.scene.Parent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;
import no.hal.patience.fx.PilesView;
import no.hal.patience.fourxfour.core.FourXFour;

public class FourXFourApp extends PatienceApp {

    @Override
    public Parent createContent() {
        PilesView suits = piles("suits", SPACING, offset(1, 0), offset(1, 0));
        PilesView stacks = piles("stacks", SPACING, offset(0, 40), offset(0, 40));
        VBox root = new VBox(SPACING, suits, stacks);

        new PatienceController<>(root, FourXFour::new);
        return new FitPane(root, 8 * CARD_WIDTH + 7 * SPACING, 2 * CARD_HEIGHT + SPACING + 6 * 40);
    }

    public static void main(final String[] args) {
        launch(FourXFourApp.class, args);
    }
}
