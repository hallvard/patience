package no.hal.patience.solitaire.fx;

import static no.hal.patience.fx.Views.*;

import javafx.geometry.Dimension2D;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;
import no.hal.patience.fx.PilesView;
import no.hal.patience.solitaire.core.Solitaire;

public class SolitaireApp extends PatienceApp {

    private static final double PITCH = CARD_WIDTH + SPACING;
    // the stacks are at least this tall, so the layout doesn't change size at every card, but they grow when they have to
    private static final double MIN_STACKS_HEIGHT = CARD_HEIGHT + 6 * 10 + 3 * 30;
    // the waste fans out three cards to the right, so the column to the left of the stacks in landscape is this wide
    private static final double SIDE_WIDTH = CARD_WIDTH + 2 * 30;

    /**
     * The suits are above the right-hand stacks. The deck and the waste are in a column to the left of the stacks when the window is wide,
     * and below the left-hand stacks (the fanned waste cards reach into the next column) when it is tall.
     */
    private static class Board extends Pane implements FitPane.Adaptive {

        private final PileView deck, deck2;
        private final PilesView suits, stacks;
        private boolean landscape = false;

        Board(final PileView deck, final PileView deck2, final PilesView suits, final PilesView stacks) {
            this.deck = deck;
            this.deck2 = deck2;
            this.suits = suits;
            this.stacks = stacks;
            getChildren().addAll(deck, deck2, suits, stacks);
        }

        private double stacksHeight() {
            return Math.max(MIN_STACKS_HEIGHT, stacks.prefHeight(-1));
        }

        @Override
        public Dimension2D designSize(final boolean landscape) {
            final double width = Math.max(7 * PITCH - SPACING, stacks.prefWidth(-1));
            if (landscape) {
                return new Dimension2D(SIDE_WIDTH + SPACING + width, Math.max(2 * CARD_HEIGHT + SPACING, CARD_HEIGHT + SPACING + stacksHeight()));
            }
            return new Dimension2D(width, 2 * (CARD_HEIGHT + SPACING) + stacksHeight());
        }

        @Override
        public void setLandscape(final boolean landscape) {
            if (this.landscape != landscape) {
                this.landscape = landscape;
                requestLayout();
            }
        }

        @Override
        protected double computePrefWidth(final double height) {
            return designSize(landscape).getWidth();
        }

        @Override
        protected double computePrefHeight(final double width) {
            return designSize(landscape).getHeight();
        }

        @Override
        protected void layoutChildren() {
            super.layoutChildren();
            final double stacksY = CARD_HEIGHT + SPACING;
            if (landscape) {
                final double stacksX = SIDE_WIDTH + SPACING;
                suits.relocate(stacksX + 3 * PITCH, 0);
                stacks.relocate(stacksX, stacksY);
                deck.relocate(0, 0);
                deck2.relocate(0, stacksY);
            } else {
                suits.relocate(3 * PITCH, 0);
                stacks.relocate(0, stacksY);
                final double bottomY = stacksY + stacksHeight() + SPACING;
                deck.relocate(0, bottomY);
                deck2.relocate(PITCH, bottomY);
            }
        }
    }

    @Override
    public Parent createContent() {
        PileView deck = pile("deck", offset(0, 0), null);
        PileView deck2 = pile("deck2", null, offset(30, 0));
        deck2.setMaxFannedCards(3);
        PilesView suits = piles("suits", SPACING, offset(1, 0), offset(1, 0));
        PilesView stacks = piles("stacks", SPACING, offset(0, 10), offset(0, 30));
        Board root = new Board(deck, deck2, suits, stacks);

        new PatienceController<>(root, Solitaire::new);
        return new FitPane(root, 7 * PITCH - SPACING, 2 * CARD_HEIGHT);
    }

    public static void main(final String[] args) {
        launch(SolitaireApp.class, args);
    }
}
