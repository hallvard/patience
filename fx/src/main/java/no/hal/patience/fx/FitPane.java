package no.hal.patience.fx;

import javafx.scene.Node;
import javafx.scene.layout.Region;

/**
 * Scales its content uniformly to fit, and centers it, so the layout works on any screen size and follows rotation.
 * The content is laid out in a design size of at least the given size, so it doesn't rescale when a pile grows.
 */
public class FitPane extends Region {

    private final Node content;
    private final double minDesignWidth, minDesignHeight;

    public FitPane(final Node content, final double minDesignWidth, final double minDesignHeight) {
        this.content = content;
        this.minDesignWidth = minDesignWidth;
        this.minDesignHeight = minDesignHeight;
        content.setManaged(false);
        getChildren().add(content);
        setMinSize(0, 0);
    }

    public Node getContent() {
        return content;
    }

    @Override
    protected void layoutChildren() {
        final double designWidth = Math.max(minDesignWidth, content.prefWidth(-1));
        final double designHeight = Math.max(minDesignHeight, content.prefHeight(-1));
        content.resize(designWidth, designHeight);
        final double scale = Math.min(getWidth() / designWidth, getHeight() / designHeight);
        content.setScaleX(scale);
        content.setScaleY(scale);
        // scaling is around the center of the content
        content.relocate((getWidth() - designWidth) / 2.0, (getHeight() - designHeight) / 2.0);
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
