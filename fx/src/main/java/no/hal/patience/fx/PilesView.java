package no.hal.patience.fx;

import java.util.ArrayList;
import java.util.List;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Dimension2D;
import javafx.scene.layout.Pane;
import no.hal.patience.fx.util.FxUtil;
import no.hal.patience.fx.util.NodeAlignment;

public class PilesView extends Pane {

    private List<PilesView> pileParents = null;

    public PilesView() {
        piles.addListener((ListChangeListener.Change<? extends Object> change) -> updateChildren());
        pileSpacing.addListener(layoutChangeListener);
        registerPileViewPropertyListeners();
    }

    private ChangeListener<Object> layoutChangeListener = (observable, oldValue, newValue) -> updateLayout();

    //

    private ObservableList<PileView> piles = FXCollections.observableArrayList();

    public ObservableList<PileView> getPiles() {
        return piles;
    }

    public SimpleDoubleProperty pileSpacing = new SimpleDoubleProperty(1.0);

    public ObservableValue<Number> pileSpacingProperty() {
        return pileSpacing;
    }

    public double getPileSpacing() {
        return pileSpacing.get();
    }

    public void setPileSpacing(double spacing) {
        pileSpacing.set(spacing);
    }

    //

    private void initPileParents() {
        pileParents = new ArrayList<>();
        for (var child : lookupAll("PilesView")) {
            if (child != this && child instanceof PilesView pilesView) {
                pileParents.add(pilesView);
            }
        }
        if (pileParents.isEmpty()) {
            pileParents.add(this);
        }
    }

    protected void updateChildren() {
        if (pileParents == null) {
            initPileParents();
        }
        for (PilesView pileParent : pileParents) {
            pileParent.getChildren().clear();
        }
        int pileNum = 0;
        for (PileView pile : piles) {
            var pileParent = pileParents.get(pileNum % pileParents.size());
            pileParent.getChildren().add(pile);
            pileNum++;
        }
        updateLayout();
	}

	protected void updateLayout() {
        if (pileParents == null) {
            initPileParents();
        }
        int pileNum = 0;
        for (PileView pile : piles) {
            var pileParent = pileParents.get(pileNum % pileParents.size());
            pile.setCardScaling(pileParent.getPilesCardScaling());
            pile.setFaceDownOffset(pileParent.getPilesFaceDownOffset());
            pile.setFaceUpOffset(pileParent.getPilesFaceUpOffset());
            pile.setFanAngle(pileParent.getPilesFanAngle());
            pileNum++;
        }
        for (PilesView pileParent : pileParents) {
            if (pileParent != this) {
                pileParent.updateLayout();
            }
        }
        // the piles are placed in the layout pass, since they change size when cards are added
        requestLayout();
	}

    private List<PileView> pileChildren() {
        List<PileView> pileViews = new ArrayList<>();
        for (var child : getChildren()) {
            if (child instanceof PileView pile) {
                pileViews.add(pile);
            }
        }
        return pileViews;
    }

    // the piles flow from left to right, and wrap to a new line when they would be wider than this (0 means no wrapping)
    private double wrapWidth = 0.0;

    public double getWrapWidth() {
        return wrapWidth;
    }
    public void setWrapWidth(final double wrapWidth) {
        this.wrapWidth = wrapWidth;
        requestLayout();
    }

    /** Places the piles, if apply is true, and returns the size they need. */
    private Dimension2D flow(final boolean apply) {
        double x = 0.0, y = 0.0, lineHeight = 0.0, width = 0.0;
        for (PileView pile : pileChildren()) {
            final double w = pile.prefWidth(-1), h = pile.prefHeight(-1);
            if (wrapWidth > 0.0 && x > 0.0 && x + w > wrapWidth) {
                x = 0.0;
                y += lineHeight + getPileSpacing();
                lineHeight = 0.0;
            }
            if (apply) {
                pile.setLayoutX(x);
                pile.setLayoutY(y);
            }
            x += w;
            width = Math.max(width, x);
            lineHeight = Math.max(lineHeight, h);
            x += getPileSpacing();
        }
        return new Dimension2D(width, y + lineHeight);
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        flow(true);
    }

    @Override
    protected double computePrefWidth(final double height) {
        return pileChildren().isEmpty() ? super.computePrefWidth(height) : flow(false).getWidth();
    }

    @Override
    protected double computePrefHeight(final double width) {
        return pileChildren().isEmpty() ? super.computePrefHeight(width) : flow(false).getHeight();
    }

	//
	
	public void locate(NodeAlignment xAlignment, NodeAlignment yAlignment) {
		NodeAlignment.locate(this, xAlignment, yAlignment);
	}

	public void xLocate(NodeAlignment xAlignment) {
		NodeAlignment.xLocate(this, xAlignment);
	}
	public void yLocate(NodeAlignment yAlignment) {
		NodeAlignment.yLocate(this, yAlignment);
    }
    
    // pile view properties, overrides those on children if set

    protected void registerPileViewPropertyListeners() {
        pilesCardScaling.addListener((prop, oldValue, newValue) -> FxUtil.setPileViewProperties(PileView::cardScalingProperty, (Double) newValue, getPiles()));
        pilesFaceDownOffset.addListener((prop, oldValue, newValue) -> FxUtil.setPileViewProperties(PileView::faceDownOffsetProperty, newValue, getPiles()));
        pilesFaceUpOffset.addListener((prop, oldValue, newValue) -> FxUtil.setPileViewProperties(PileView::faceUpOffsetProperty, newValue, getPiles()));
    }

    //

	private SimpleDoubleProperty pilesCardScaling = new SimpleDoubleProperty(1.0);

	public ObservableValue<Number> pilesCardScalingProperty() {
		return pilesCardScaling;
	}
	public double getPilesCardScaling() {
		return pilesCardScaling.get();
	}
	public void setPilesCardScaling(final double scaling) {
		pilesCardScaling.set(scaling);
    }
    
    //

	private SimpleObjectProperty<Dimension2D> pilesFaceDownOffset = new SimpleObjectProperty<Dimension2D>(new Dimension2D(10.0,  10.0));

	public ObservableValue<Dimension2D> pilesFaceDownOffsetProperty() {
		return pilesFaceDownOffset;
	}
	public Dimension2D getPilesFaceDownOffset() {
		return pilesFaceDownOffset.get();
	}
	public void setPilesFaceDownOffset(final Dimension2D offset) {
		pilesFaceDownOffset.set(offset);
    }
    
    //

	private SimpleObjectProperty<Dimension2D> pilesFaceUpOffset = new SimpleObjectProperty<Dimension2D>(new Dimension2D(10.0,  10.0));

	public ObservableValue<Dimension2D> pilesFaceUpOffsetProperty() {
		return pilesFaceUpOffset;
	}
	public Dimension2D getPilesFaceUpOffset() {
		return pilesFaceUpOffset.get();
	}
	public void setPilesFaceUpOffset(final Dimension2D offset) {
		pilesFaceUpOffset.set(offset);
	}


    //

    private SimpleDoubleProperty pilesFanAngle = new SimpleDoubleProperty(0.0);

    /** The angle in degrees between neighbouring cards in the piles, so they are fanned out like a hand of cards. */
    public double getPilesFanAngle() {
        return pilesFanAngle.get();
    }
    public void setPilesFanAngle(final double angle) {
        pilesFanAngle.set(angle);
        updateLayout();
    }
}
