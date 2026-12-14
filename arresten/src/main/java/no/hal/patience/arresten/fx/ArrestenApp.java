package no.hal.patience.arresten.fx;

import static no.hal.patience.fx.Views.*;

import java.util.List;

import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import no.hal.patience.arresten.core.Arresten;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;
import no.hal.patience.fx.PilesView;

public class ArrestenApp extends PatienceApp {

    private static final String DOWN = "Building down", UP_AND_DOWN = "Building up and down (easier)";

    private static final double OFFSET = 40;
    // the stacks fan out sideways, up to five cards, from the column in the middle
    private static final double SIDE_WIDTH = CARD_WIDTH + 4 * OFFSET, ROW_PITCH = CARD_HEIGHT + SPACING;
    private static final double MIDDLE_X = SIDE_WIDTH + SPACING, RIGHT_X = MIDDLE_X + CARD_WIDTH + SPACING;
    private static final double WIDTH = RIGHT_X + SIDE_WIDTH, HEIGHT = 5 * ROW_PITCH - SPACING;

    @Override
    public List<String> getVariants() {
        return List.of(DOWN, UP_AND_DOWN);
    }

    /**
     * The stacks of one side, where each row is placed by its number, and the cards go out from the middle, so the stack is
     * anchored there: the first card of a stack is at the middle, and the free card is the outermost.
     */
    private static class SideView extends PilesView {

        private final boolean left;

        SideView(final boolean left) {
            this.left = left;
        }

        @Override
        protected void layoutChildren() {
            super.layoutChildren();
            final Arresten game = (Arresten) PatienceController.of(getParent()).getPatience();
            for (var child : getChildren()) {
                if (child instanceof PileView pile) {
                    final double x = (left ? SIDE_WIDTH - pile.prefWidth(-1) : 0);
                    pile.relocate(x, game.rowOf(pile.getPile()) * ROW_PITCH);
                }
            }
        }

        @Override
        protected double computePrefWidth(final double height) {
            return SIDE_WIDTH;
        }

        @Override
        protected double computePrefHeight(final double width) {
            return 5 * ROW_PITCH - SPACING;
        }
    }

    /** The suit piles in a column. */
    private static class ColumnView extends PilesView {

        @Override
        protected void layoutChildren() {
            super.layoutChildren();
            int row = 0;
            for (var child : getChildren()) {
                if (child instanceof PileView pile) {
                    pile.relocate(0, row * ROW_PITCH);
                    row++;
                }
            }
        }

        @Override
        protected double computePrefWidth(final double height) {
            return CARD_WIDTH;
        }

        @Override
        protected double computePrefHeight(final double width) {
            return 4 * ROW_PITCH - SPACING;
        }
    }

    @Override
    public Parent createContent() {
        final boolean upAndDown = UP_AND_DOWN.equals(getVariant());
        // the cards of the left stacks go leftwards from the middle, and the others rightwards
        SideView left = new SideView(true);
        left.setId("leftView");
        left.setPilesFaceDownOffset(offset(-OFFSET, 0));
        left.setPilesFaceUpOffset(offset(-OFFSET, 0));
        SideView right = new SideView(false);
        right.setId("rightView");
        right.setPilesFaceDownOffset(offset(OFFSET, 0));
        right.setPilesFaceUpOffset(offset(OFFSET, 0));
        ColumnView suits = new ColumnView();
        suits.setId("suitsView");
        suits.setPilesFaceDownOffset(offset(1, 0));
        suits.setPilesFaceUpOffset(offset(1, 0));
        // the arrest is above the suit piles, in the empty place in the top row
        PileView arrest = pile("arrest", null, offset(0, 0));
        left.relocate(0, 0);
        arrest.relocate(MIDDLE_X, 0);
        suits.relocate(MIDDLE_X, ROW_PITCH);
        right.relocate(RIGHT_X, 0);
        Pane root = new Pane(left, right, suits, arrest);

        new PatienceController<>(root, () -> new Arresten(upAndDown));
        return new FitPane(root, WIDTH, HEIGHT);
    }

    public static void main(final String[] args) {
        launch(ArrestenApp.class, args);
    }
}
