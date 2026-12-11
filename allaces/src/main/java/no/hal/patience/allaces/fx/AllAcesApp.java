package no.hal.patience.allaces.fx;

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
import no.hal.patience.allaces.core.AllAces;

public class AllAcesApp extends PatienceApp {

    @Override
    public Parent createContent() {
        PilesView stacks = piles("stacks", SPACING, null, offset(0, 20));
        PileView deck = pile("deck", offset(0, 0), null);
        PileView deck2 = pile("deck2", null, offset(1, 0));
        HBox bottom = new HBox(SPACING, deck, deck2);
        VBox root = new VBox(SPACING, stacks, bottom);

        new PatienceController<>(root, AllAces::new);
        return new FitPane(root, 4 * CARD_WIDTH + 3 * SPACING, 2 * CARD_HEIGHT + SPACING + 12 * 20);
    }

    public static void main(final String[] args) {
        launch(AllAcesApp.class, args);
    }
}
