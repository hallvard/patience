package no.hal.patience.freecell.fx;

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
import no.hal.patience.freecell.core.FreeCell;

public class FreeCellApp extends PatienceApp {

    private static final String ALTERNATING = "Alternating colors", SAME_SUIT = "Same suit (Ulrich)";

    @Override
    public java.util.List<String> getVariants() {
        return java.util.List.of(ALTERNATING, SAME_SUIT);
    }

    @Override
    public Parent createContent() {
        final FreeCell.Building building = (SAME_SUIT.equals(getVariant()) ? FreeCell.Building.SAME_SUIT : FreeCell.Building.ALTERNATING_COLORS);
        // four free cells and four suits, in the columns of the stacks
        PilesView freeCells = piles("freeCells", SPACING, null, null);
        PilesView suits = piles("suits", SPACING, offset(1, 0), offset(1, 0));
        HBox top = new HBox(SPACING, freeCells, suits);
        PilesView stacks = piles("stacks", SPACING, null, offset(0, 40));
        VBox root = new VBox(SPACING, top, stacks);

        new PatienceController<>(root, () -> new FreeCell(building));
        return new FitPane(root, 8 * CARD_WIDTH + 7 * SPACING, 2 * CARD_HEIGHT + SPACING + 12 * 40);
    }

    public static void main(final String[] args) {
        launch(FreeCellApp.class, args);
    }
}
