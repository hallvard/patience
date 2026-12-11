package no.hal.patience.idiot.fx;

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
import no.hal.patience.idiot.core.Idiot;

public class IdiotApp extends PatienceApp {

    @Override
    public Parent createContent() {
        PileView deck = pile("deck", offset(0, 0), null);
        PileView deck2 = pile("deck2", null, offset(30, 0));
        deck2.setMaxFannedCards(3);
        PileView extras = pile("extras", offset(3, 0), null);
        // the stacks are in the same columns as the suits, the extras and the deck on the right
        PilesView suits = piles("suits", SPACING, offset(1, 0), offset(1, 0));
        PilesView stacks = piles("stacks", SPACING, null, offset(0, 30));
        HBox middle = new HBox(SPACING, stacks, extras);
        HBox bottom = new HBox(SPACING, deck, deck2);
        VBox root = new VBox(SPACING, suits, middle, bottom);

        new PatienceController<>(root, Idiot::new);
        return new FitPane(root, 4 * CARD_WIDTH + 3 * SPACING + 2 * CARD_WIDTH, 3 * CARD_HEIGHT + 2 * SPACING + 9 * 30);
    }

    public static void main(final String[] args) {
        launch(IdiotApp.class, args);
    }
}
