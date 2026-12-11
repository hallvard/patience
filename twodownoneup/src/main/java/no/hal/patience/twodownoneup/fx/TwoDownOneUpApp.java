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
        // the piles are distributed over the three rows, which are the piles views inside the stacks view
        VBox rows = new VBox(SPACING);
        for (int i = 0; i < 3; i++) {
            PilesView row = new PilesView();
            row.setPileSpacing(20);
            row.setPilesFaceDownOffset(offset(20, 0));
            row.setPilesFaceUpOffset(offset(40, 0));
            rows.getChildren().add(row);
        }
        PilesView stacks = piles("stacks", 1, null, null);
        stacks.getChildren().add(rows);
        VBox root = new VBox(SPACING, suits, stacks);

        new PatienceController<>(root, TwoDownOneUp::new);
        return new FitPane(root, 6 * (CARD_WIDTH + 80 + 20), 4 * CARD_HEIGHT + 4 * SPACING);
    }

    public static void main(final String[] args) {
        launch(TwoDownOneUpApp.class, args);
    }
}
