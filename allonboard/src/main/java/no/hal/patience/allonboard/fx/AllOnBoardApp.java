package no.hal.patience.allonboard.fx;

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
import no.hal.patience.allonboard.core.AllOnBoard;

public class AllOnBoardApp extends PatienceApp {

    @Override
    public Parent createContent() {
        // the piles are distributed over the four rows, which are the piles views inside the slots view
        VBox rows = new VBox(SPACING);
        for (int i = 0; i < 4; i++) {
            PilesView row = new PilesView();
            row.setPileSpacing(1);
            row.setPilesCardScaling(0.8);
            rows.getChildren().add(row);
        }
        PilesView root = piles("slots", 1, null, null);
        root.getChildren().add(rows);

        new PatienceController<>(root, AllOnBoard::new);
        return new FitPane(root, 14 * CARD_WIDTH * 0.8, 4 * CARD_HEIGHT * 0.8 + 3 * SPACING);
    }

    public static void main(final String[] args) {
        launch(AllOnBoardApp.class, args);
    }
}
