package no.hal.patience.fan.fx;

import static no.hal.patience.fx.Views.*;

import javafx.geometry.Insets;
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
        // spread out and turned a bit, so all show, like a hand. The turned cards need space on the sides.
        final double fanSpacing = 50, fanWidth = CARD_WIDTH + 120, wrapWidth = 5 * fanWidth + 4 * fanSpacing;
        PilesView fans = piles("fans", fanSpacing, offset(40, 0), offset(40, 0));
        fans.setPilesFanAngle(7);
        fans.setWrapWidth(wrapWidth);
        VBox root = new VBox(SPACING, suits, fans);
        root.setPadding(new Insets(0, 45, 0, 45));

        new PatienceController<>(root, Fan::new);
        return new FitPane(root, wrapWidth + 90, 4 * CARD_HEIGHT + 4 * SPACING);
    }

    public static void main(final String[] args) {
        launch(FanApp.class, args);
    }
}
