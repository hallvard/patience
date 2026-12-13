package no.hal.patience.fan.fx;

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
import no.hal.patience.fan.core.Fan;

public class FanApp extends PatienceApp {

    @Override
    public Parent createContent() {
        PilesView suits = piles("suits", SPACING, offset(1, 0), offset(1, 0));
        // the fans flow from left to right and wrap. The cards in a fan are
        // spread out and turned a bit, so all show, like a hand.
        final double fanSpacing = 20, fanWidth = CARD_WIDTH + 120 + 80, wrapWidth = 5 * fanWidth + 4 * fanSpacing;
        PilesView fans = piles("fans", fanSpacing, offset(40, 0), offset(40, 0));
        fans.setPilesFanAngle(7);
        fans.setWrapWidth(wrapWidth);
        VBox root = new VBox(SPACING, suits, fans);

        new PatienceController<>(root, Fan::new);
        return new FitPane(root, wrapWidth, 4 * CARD_HEIGHT + 4 * SPACING);
    }

    public static void main(final String[] args) {
        launch(FanApp.class, args);
    }
}
