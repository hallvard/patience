package no.hal.patience.fx;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Dimension2D;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.transform.Rotate;
import javafx.scene.layout.Region;

import no.hal.patience.Card;
import no.hal.patience.Pile;
import no.hal.patience.fx.util.NodeAlignment;
import no.hal.patience.util.CardsListener;

public class PileView extends Region implements CardsListener<Pile> {

	private Pile pile;

	public PileView() {
		this(null);
	}

	public PileView(final Pile pile) {
        faceDownOffset.addListener(layoutChangeListener);
		faceUpOffset.addListener(layoutChangeListener);
        cardScaling.addListener(layoutChangeListener);
        cardNames.addListener((ListChangeListener.Change<? extends Object> change) -> updateCardViews());
        cards.addListener((ListChangeListener.Change<? extends Object> change) -> updateChildren());
        setPile(pile);
	}

    @Override
    public String toString() {
        return super.toString() + " for " + pile;
    }

	public Pile getPile() {
		return pile;
	}

	public void setPile(final Pile pile) {
		if (this.pile != null) {
			pile.removeCardsListener(this);
		}
		this.pile = pile;
		if (this.pile != null) {
			pile.addCardsListener(this);
		}
        updateCardNames();
	}

	//

	private final ChangeListener<Object> layoutChangeListener = (observable, oldValue, newValue)  -> updateLayout();

	//

	private final ObservableList<String> cardNames = FXCollections.observableArrayList();
    
	public ObservableList<String> getCardNames() {
        return cardNames;
	}
    
    private final ObservableList<CardView> cards = FXCollections.observableArrayList();

    public ObservableList<CardView> getCards() {
        return cards;
    }

	//

	private SimpleDoubleProperty cardScaling = new SimpleDoubleProperty(1.0);

	public SimpleDoubleProperty cardScalingProperty() {
		return cardScaling;
	}
	public double getCardScaling() {
		return cardScaling.get();
	}
	public void setCardScaling(final double scaling) {
		cardScaling.set(scaling);
	}

    //

	private SimpleObjectProperty<Dimension2D> faceDownOffset = new SimpleObjectProperty<Dimension2D>(new Dimension2D(10.0,  10.0));

	public SimpleObjectProperty<Dimension2D> faceDownOffsetProperty() {
		return faceDownOffset;
	}
	public Dimension2D getFaceDownOffset() {
		return faceDownOffset.get();
	}
	public void setFaceDownOffset(final Dimension2D offset) {
		faceDownOffset.set(offset);
	}

    //
    
	private SimpleObjectProperty<Dimension2D> faceUpOffset = new SimpleObjectProperty<Dimension2D>(new Dimension2D(10.0,  10.0));

	public SimpleObjectProperty<Dimension2D> faceUpOffsetProperty() {
		return faceUpOffset;
	}
	public Dimension2D getFaceUpOffset() {
		return faceUpOffset.get();
	}
	public void setFaceUpOffset(final Dimension2D offset) {
		faceUpOffset.set(offset);
	}

	//

    private String getCardName(Card card) {
        return (card.isFaceDown() ? "~" : "") + card.getSuit().name().substring(0, 1).toUpperCase() + card.getFace();
    }

    @Override
    public void cardsChanged(Pile cards, List<Card> oldCards, List<Card> newCards) {
        updateCardNames();
    }

	protected void updateCardNames() {
        if (pile != null) {
            this.cardNames.setAll(pile.getAllCards().stream().map(this::getCardName).collect(Collectors.toList()));
        }
        if (this.cardNames.isEmpty()) {
            // placeholder
            this.cardNames.setAll("");
        }
	}

	protected void updateCardViews() {
        // System.out.println("Updating card views for " + getCardNames());
		final Collection<CardView> newCards = new ArrayList<CardView>();
		for (var cardName: cardNames) {
			var faceUp = true;
			if (cardName.startsWith("~")) {
				faceUp = false;
				cardName = cardName.substring(1);
			}
			newCards.add(new CardView(cardName, faceUp));
		}
		getCards().setAll(newCards);
	}

	protected void updateChildren() {
        getChildren().clear();
        getChildren().addAll(cards);
        // System.out.println("Updating children layout (" + getChildren().size()  + ") for " + getCardNames());
		updateLayout();
	}

	protected void updateLayout() {
        // turned cards stick out, so the pile starts at the left and top of the cards, and its size includes them
        double minX = 0.0, minY = 0.0, maxX = 0.0, maxY = 0.0;
        if (fanAngle != 0.0) {
            double px = 0.0, py = 0.0;
            int num = 0;
            for (final CardView cardNode : cards) {
                final double w = cardNode.prefWidth(-1), h = cardNode.prefHeight(-1), radians = Math.toRadians(getCardAngle(num, cards.size()));
                final double sin = Math.sin(radians), cos = Math.cos(radians);
                for (final double[] corner : new double[][] { { 0, 0 }, { w, 0 }, { 0, h }, { w, h } }) {
                    // the card is turned around the middle of its bottom
                    final double dx = corner[0] - w / 2.0, dy = corner[1] - h;
                    final double cx = px + w / 2.0 + dx * cos - dy * sin, cy = py + h + dx * sin + dy * cos;
                    minX = Math.min(minX, cx);
                    maxX = Math.max(maxX, cx);
                    minY = Math.min(minY, cy);
                    maxY = Math.max(maxY, cy);
                }
                final Dimension2D offset = getCardOffset(cardNode, num, cards.size());
                px += offset.getWidth();
                py += offset.getHeight();
                num++;
            }
        }
        if (fanAngle == 0.0) {
            // an offset to the left or up makes the cards go that way, so the pile starts at the first card that is the furthest that way
            double px = 0.0, py = 0.0;
            int num = 0;
            for (final CardView cardNode : cards) {
                minX = Math.min(minX, px);
                minY = Math.min(minY, py);
                final Dimension2D offset = getCardOffset(cardNode, num, cards.size());
                px += offset.getWidth();
                py += offset.getHeight();
                num++;
            }
        }
        double x = -minX, y = -minY;
        double tx = 0.0, ty = 0.0;
        double width = 0.0, height = 0.0;
        int cardNum = 0, cardCount = 0;
        for (final CardView cardNode : cards) {
			if (cardNode == dragging) {
				tx += draggingOffset.getWidth();
                ty += draggingOffset.getHeight();
				cardCount++;
			}
			if (dragCardCount >= 0 && cardCount > dragCardCount) {
				cardCount = 0;
				tx -= draggingOffset.getWidth();
				ty -= draggingOffset.getHeight();
			} else if (cardCount > 0) {
				cardCount++;
			}
			// scaling is around the center of the card, so the card is moved to make its scaled top left corner be at x, y
			cardNode.setLayoutX(x - cardNode.prefWidth(-1) * (1.0 - getCardScaling()) / 2.0);
			cardNode.setLayoutY(y - cardNode.prefHeight(-1) * (1.0 - getCardScaling()) / 2.0);
            if (fanAngle != 0.0) {
                cardNode.getTransforms().setAll(new Rotate(getCardAngle(cardNum, cards.size()), cardNode.prefWidth(-1) / 2.0, cardNode.prefHeight(-1)));
            } else if (! cardNode.getTransforms().isEmpty()) {
                cardNode.getTransforms().clear();
            }
            cardNode.setTranslateX(tx);
            cardNode.setTranslateY(ty);
			final Dimension2D offset = getCardOffset(cardNode, cardNum, cards.size());
			cardNode.setScaleX(getCardScaling());
			cardNode.setScaleY(getCardScaling());
			width = Math.max(width, x + cardNode.prefWidth(-1) * getCardScaling());
			height = Math.max(height, y + cardNode.prefHeight(-1) * getCardScaling());
			x += offset.getWidth();
            y += offset.getHeight();
			cardNum++;
		}
		if (fanAngle != 0.0 && ! cards.isEmpty()) {
			width = maxX - minX;
			height = maxY - minY;
		}
		contentWidth = width;
		contentHeight = height;
		setWidth(width);
		setHeight(height);
		requestLayout();
	}

	// the size of the cards, so that parents can lay out the pile, and so that it doesn't change while dragging
	private double contentWidth = 0.0, contentHeight = 0.0;

	@Override
	protected double computePrefWidth(final double height) {
		return contentWidth;
	}

	@Override
	protected double computePrefHeight(final double width) {
		return contentHeight;
	}

	// only the last cards are fanned out, the cards below are stacked, so the pile doesn't grow wide or tall (0 means all)
	private int maxFannedCards = 0;

	public int getMaxFannedCards() {
		return maxFannedCards;
	}
	public void setMaxFannedCards(final int maxFannedCards) {
		this.maxFannedCards = maxFannedCards;
		updateLayout();
	}

	private double fanAngle = 0.0;

	public double getFanAngle() {
		return fanAngle;
	}
	/** The angle in degrees between neighbouring cards, which are turned around the bottom middle of the card, like a hand of cards. */
	public void setFanAngle(final double fanAngle) {
		if (this.fanAngle != fanAngle) {
			this.fanAngle = fanAngle;
			updateLayout();
		}
	}

	// the cards are centered around straight up, but the whole fan is not wider than a fan of four cards
	private static final int MAX_FAN_STEPS = 3;

	private double getCardAngle(final int cardPos, final int cardCount) {
		final double step = (cardCount > MAX_FAN_STEPS + 1 ? fanAngle * MAX_FAN_STEPS / (cardCount - 1) : fanAngle);
		return (cardPos - (cardCount - 1) / 2.0) * step;
	}

	protected Dimension2D getCardOffset(final CardView cardNode, final int cardPos, final int cardCount) {
		if (maxFannedCards > 0 && cardPos < cardCount - maxFannedCards) {
			return new Dimension2D(0.0, 0.0);
		}
		return cardNode.isFaceUp() ? getFaceUpOffset() : getFaceDownOffset();
	}

	//

	private Node dragging = null;
	private int dragCardCount = 1;
	private Point2D draggingStart = null;
	private Dimension2D draggingOffset = null;

	protected int getElementIndexAt(final Point2D scenePoint) {
		final List<CardView> children = cards;
		for (int i = children.size() - 1; i >= 0; i--) {
			final CardView child = children.get(i);
			if (child.contains(child.sceneToLocal(scenePoint))) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * Whether the point is over the bottom card, i.e. the first one, and not over another card. The top cards are not
	 * looked at, as they are the ones being dragged, and are somewhere else.
	 */
	public boolean isOverBottomCard(final Point2D scenePoint, final int ignoredTopCards) {
		if (cards.size() < 2) {
			return false;
		}
		for (int i = cards.size() - 1 - ignoredTopCards; i >= 0; i--) {
			if (cards.get(i).contains(cards.get(i).sceneToLocal(scenePoint))) {
				return i == 0;
			}
		}
		return false;
	}

	public void startDragging(final Point2D point, final CardView node, final int dragCardCount) {
		final int elementPos = getElementIndexAt(point);
		if (elementPos >= 0) {
			dragging = cards.get(elementPos);
			draggingStart = new Point2D(point.getX(), point.getY());
			this.dragCardCount = (dragCardCount >= 0 ? dragCardCount : cards.size() - elementPos);
		}
	}

	public void drag(final Point2D point) {
		if (dragging != null && draggingStart != null) {
			// the offset is in the coordinates of this view, which may be scaled in the scene
			final Point2D start = sceneToLocal(draggingStart), current = sceneToLocal(point);
			draggingOffset = new Dimension2D(current.getX() - start.getX(), current.getY() - start.getY());
			updateLayout();
		}
    }
    
    public boolean isDragging() {
        return draggingOffset != null;
    }

    public boolean hasDragged(double distance) {
        if (draggingOffset == null) {
            return false;
        }
        double dx = draggingOffset.getWidth(), dy = draggingOffset.getHeight();
        return Math.sqrt(dx * dx + dy * dy) > distance;
    }

	public int getDragPos() {
		return cards.size() - dragCardCount;
	}

	public void stopDragging(final Point2D point) {
		dragging = null;
		draggingStart = null;
		draggingOffset = null;
		dragCardCount = 0;
		updateLayout();
	}

	//

	public void locate(final NodeAlignment xAlignment, final NodeAlignment yAlignment) {
		NodeAlignment.locate(this, xAlignment, yAlignment);
	}

	public void xLocate(final NodeAlignment xAlignment) {
		NodeAlignment.xLocate(this, xAlignment);
	}
	public void yLocate(final NodeAlignment yAlignment) {
		NodeAlignment.yLocate(this, yAlignment);
	}
}
