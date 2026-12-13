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
        // the piles are distributed over the three rows, which are the piles views inside the fans view
        VBox rows = new VBox(SPACING);
        for (int i = 0; i < 3; i++) {
            PilesView row = new PilesView();
            row.setPileSpacing(20);
            // all four cards of a fan show, side by side
            row.setPilesFaceDownOffset(offset(40, 0));
            row.setPilesFaceUpOffset(offset(40, 0));
            rows.getChildren().add(row);
        }
        PilesView fans = piles("fans", 1, null, null);
        fans.getChildren().add(rows);
        VBox root = new VBox(SPACING, suits, fans);

        new PatienceController<>(root, Fan::new);
        return new FitPane(root, 5 * (CARD_WIDTH + 120 + 20), 4 * CARD_HEIGHT + 4 * SPACING);
    }

    public static void main(final String[] args) {
        launch(FanApp.class, args);
    }
}
