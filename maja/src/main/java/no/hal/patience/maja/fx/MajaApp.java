package no.hal.patience.maja.fx;

import static no.hal.patience.fx.Views.*;

import javafx.scene.Parent;
import javafx.scene.layout.VBox;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PilesView;
import no.hal.patience.maja.core.Maja;

public class MajaApp extends PatienceApp {

    private static final int PER_LINE = 5;
    private static final double WIDTH = PER_LINE * CARD_WIDTH + (PER_LINE - 1) * SPACING;
    private static final double STACK_OFFSET = 40;

    @Override
    public Parent createContent() {
        PilesView suits = piles("suits", SPACING, offset(1, 0), offset(1, 0));
        // the stacks grow downward, and wrap in two lines so the cards are large on a narrow screen
        PilesView stacks = piles("stacks", SPACING, offset(0, STACK_OFFSET), offset(0, STACK_OFFSET));
        stacks.setWrapWidth(WIDTH);
        VBox root = new VBox(SPACING, suits, stacks);

        new PatienceController<>(root, Maja::new);
        // the tallest stack of each line at the start has eight cards
        return new FitPane(root, WIDTH, CARD_HEIGHT + SPACING + 2 * (CARD_HEIGHT + 7 * STACK_OFFSET) + SPACING);
    }

    public static void main(final String[] args) {
        launch(MajaApp.class, args);
    }
}
