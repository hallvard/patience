package no.hal.patience.twodownoneup.fx;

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
import no.hal.patience.twodownoneup.core.TwoDownOneUp;

public class TwoDownOneUpApp extends PatienceApp {

    @Override
    public Parent createContent() {
        PilesView suits = piles("suits", SPACING, offset(1, 0), offset(1, 0));
        // the stacks flow from left to right and wrap, since they grow to the right
        final double wrapWidth = 6 * (CARD_WIDTH + 80) + 5 * 20;
        PilesView stacks = piles("stacks", 20, offset(20, 0), offset(40, 0));
        stacks.setWrapWidth(wrapWidth);
        VBox root = new VBox(SPACING, suits, stacks);

        new PatienceController<>(root, TwoDownOneUp::new);
        return new FitPane(root, wrapWidth, 4 * CARD_HEIGHT + 4 * SPACING);
    }

    public static void main(final String[] args) {
        launch(TwoDownOneUpApp.class, args);
    }
}
