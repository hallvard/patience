package no.hal.patience.solitaire.fx;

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
import no.hal.patience.solitaire.core.Solitaire;

public class SolitaireApp extends PatienceApp {

    @Override
    public Parent createContent() {
        // the suits are above the right-hand stacks, the deck and the waste (whose fanned cards reach into the next column) below the left-hand ones
        PileView deck = pile("deck", offset(0, 0), null);
        PileView deck2 = pile("deck2", null, offset(30, 0));
        deck2.setMaxFannedCards(3);
        PilesView suits = piles("suits", SPACING, offset(1, 0), offset(1, 0));
        final double pitch = CARD_WIDTH + SPACING;
        deck2.setLayoutX(pitch);
        suits.setLayoutX(3 * pitch);
        Pane top = new Pane(suits);
        Pane bottom = new Pane(deck, deck2);
        PilesView stacks = piles("stacks", SPACING, offset(0, 10), offset(0, 30));
        VBox root = new VBox(SPACING, top, stacks, bottom);

        new PatienceController<>(root, Solitaire::new);
        return new FitPane(root, 7 * CARD_WIDTH + 6 * SPACING, 3 * CARD_HEIGHT + 2 * SPACING + 6 * 10 + 11 * 30 + 20);
    }

    public static void main(final String[] args) {
        launch(SolitaireApp.class, args);
    }
}
