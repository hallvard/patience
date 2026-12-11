package no.hal.patience.fx;

import javafx.geometry.Dimension2D;

/** Small factories for building the views of a game in code. The id is what the controller finds the views by: {@code <name>View}. */
public class Views {

    public static final double CARD_WIDTH = 150, CARD_HEIGHT = 215, SPACING = 10;

    public static Dimension2D offset(final double width, final double height) {
        return new Dimension2D(width, height);
    }

    /** A view for a category of piles, which are laid out in a row. */
    public static PilesView piles(final String name, final double spacing, final Dimension2D faceDownOffset, final Dimension2D faceUpOffset) {
        final PilesView view = new PilesView();
        view.setId(name + "View");
        view.setPileSpacing(spacing);
        if (faceDownOffset != null) {
            view.setPilesFaceDownOffset(faceDownOffset);
        }
        if (faceUpOffset != null) {
            view.setPilesFaceUpOffset(faceUpOffset);
        }
        return view;
    }

    /** A view for a single pile. */
    public static PileView pile(final String name, final Dimension2D faceDownOffset, final Dimension2D faceUpOffset) {
        final PileView view = new PileView();
        view.setId(name + "View");
        if (faceDownOffset != null) {
            view.setFaceDownOffset(faceDownOffset);
        }
        if (faceUpOffset != null) {
            view.setFaceUpOffset(faceUpOffset);
        }
        return view;
    }
}
