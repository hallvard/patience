package no.hal.patience.fx;

import javafx.geometry.Dimension2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.Region;

/**
 * Scales its content uniformly to fit, and centers it, so the layout works on any screen size and follows rotation.
 * The content is laid out in a design size of at least the given size, so it doesn't rescale when a pile grows.
 */
public class FitPane extends Region {

    /** Content that can be arranged in two ways, of which the one that is scaled the most in the pane is used. */
    public interface Adaptive {
        /** The size the content is laid out in, in the arrangement, when it is not scaled. */
        Dimension2D designSize(boolean landscape);
        void setLandscape(boolean landscape);
    }

    private final Node content;
    private final double minDesignWidth, minDesignHeight;

    public FitPane(final Node content, final double minDesignWidth, final double minDesignHeight) {
        this.content = content;
        this.minDesignWidth = minDesignWidth;
        this.minDesignHeight = minDesignHeight;
        content.setManaged(false);
        getChildren().add(content);
        setMinSize(0, 0);
        // the content is not managed, so this is not told when its wanted size changes, e.g. when a stack grows
        if (content instanceof Parent parent) {
            parent.needsLayoutProperty().addListener((prop, wasNeeded, needs) -> {
                if (needs) {
                    requestLayout();
                }
            });
        }
    }

    private double lastPrefWidth = -1, lastPrefHeight = -1;

    public Node getContent() {
        return content;
    }

    @Override
    protected void layoutChildren() {
        double designWidth, designHeight;
        if (content instanceof Adaptive adaptive) {
            final Dimension2D portrait = adaptive.designSize(false), landscape = adaptive.designSize(true);
            final boolean useLandscape = scale(landscape) > scale(portrait);
            adaptive.setLandscape(useLandscape);
            designWidth = (useLandscape ? landscape : portrait).getWidth();
            designHeight = (useLandscape ? landscape : portrait).getHeight();
        } else {
            lastPrefWidth = content.prefWidth(-1);
            lastPrefHeight = content.prefHeight(-1);
            designWidth = Math.max(minDesignWidth, lastPrefWidth);
            designHeight = Math.max(minDesignHeight, lastPrefHeight);
        }
        content.resize(designWidth, designHeight);
        final double scale = Math.min(getWidth() / designWidth, getHeight() / designHeight);
        content.setScaleX(scale);
        content.setScaleY(scale);
        // scaling is around the center of the content
        content.relocate((getWidth() - designWidth) / 2.0, (getHeight() - designHeight) / 2.0);
    }

    private double scale(final Dimension2D size) {
        return Math.min(getWidth() / size.getWidth(), getHeight() / size.getHeight());
    }

    @Override
    protected double computePrefWidth(final double height) {
        return minDesignWidth / 2.0;
    }

    @Override
    protected double computePrefHeight(final double width) {
        return minDesignHeight / 2.0;
    }
}
