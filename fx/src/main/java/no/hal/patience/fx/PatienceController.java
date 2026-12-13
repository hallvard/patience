package no.hal.patience.fx;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import javafx.event.Event;
import javafx.geometry.Point2D;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.Parent;
import javafx.scene.input.MouseEvent;
import javafx.scene.transform.NonInvertibleTransformException;

import no.hal.patience.Pile;
import no.hal.patience.Redealable;
import no.hal.patience.PilesOperation;
import no.hal.patience.fx.util.FxUtil;
import no.hal.patience.fx.util.NodeAlignment;
import no.hal.patience.Patience;
import no.hal.patience.Redealable;

/**
 * Handles the input for a game whose piles views are in the given parent, found by their ids: {@code <pile or category name>View}.
 */
public class PatienceController<T extends Patience<P>, P extends Enum<P>> {

	protected T patience;

	private final Pane pilesParent;

	public PatienceController(final Pane pilesParent, final Supplier<T> patienceFactory) {
		this.pilesParent = pilesParent;
		pilesParent.getProperties().put(PatienceController.class, this);
		hintsLayer.setMouseTransparent(true);
		hintsLayer.setManaged(false);
		pilesParent.getChildren().add(hintsLayer);
		pilesParent.addEventHandler(ShowHintsEvent.SHOW_HINTS, e -> setShowHints(e.isShow()));
		patience = patienceFactory.get();
		patience.initPiles();
		patience.updatePilesOperations();

		createPileViews(pilesParent);
		// piles that are removed from or put back in a category follow in the view
		patience.addPilesListener(this::syncPileViews);
		registerMouseListeners(pilesParent);
	}

	/** The controller of the game in the given piles parent, or null. */
	public static PatienceController<?, ?> of(final javafx.scene.Node pilesParent) {
		return (pilesParent != null && pilesParent.getProperties().get(PatienceController.class) instanceof PatienceController<?, ?> controller ? controller : null);
	}

	/** Whether the game has rounds, where the cards are dealt again. */
	public boolean hasRedeals() {
		return patience instanceof Redealable;
	}

	/** The number of redeals left, which is negative when more have been done than meant. */
	public int getRedealsLeft() {
		return (patience instanceof Redealable redealable ? redealable.getRedealsLeft() : 0);
	}

	/** Deals the cards again, if the game allows it. */
	public void redeal() {
		if (patience instanceof Redealable redealable && redealable.redeal()) {
			updateHints();
		}
	}

	public T getPatience() {
		return patience;
	}

	// the legal moves as arrows, drawn above the piles, which is the same node as the piles parent so it is scaled with it
	private final Group hintsLayer = new Group();
	private boolean showHints = false;

	public void setShowHints(final boolean showHints) {
		this.showHints = showHints;
		updateHints();
	}

	/** Redraws the arrows, when the layout is done, since the positions of the cards are used. */
	private void updateHints() {
		hintsLayer.getChildren().clear();
		if (showHints) {
			Platform.runLater(this::drawHints);
		}
	}

	private void drawHints() {
		hintsLayer.getChildren().clear();
		if (! showHints) {
			return;
		}
		try {
			// the cards may have been moved by a layout that is not done yet
			if (pilesParent.getScene() != null) {
				pilesParent.getScene().getRoot().applyCss();
				pilesParent.getScene().getRoot().layout();
			}
			// while a card is held, only the moves of the held cards are shown
			final var moves = (dragging != null
				? patience.findMoves(dragging.getPile(), dragging.getPile().getCardCount() - dragging.getDragPos())
				: patience.findMoves());
			for (var move : moves) {
				final PileView sourceView = pileViewMap.get(move.source()), targetView = pileViewMap.get(move.target());
				if (sourceView == null || targetView == null || ! sourceView.isVisible() || ! targetView.isVisible()
						|| sourceView.getCards().isEmpty() || targetView.getCards().isEmpty()) {
					continue;
				}
				final Node sourceCard = sourceView.getCards().get(Math.max(0, sourceView.getCards().size() - move.cardCount()));
				final Node targetCard = targetView.getCards().get(targetView.getCards().size() - 1);
				hintsLayer.getChildren().addAll(arrow(center(sourceCard), center(targetCard)));
			}
		} catch (final Throwable e) {
			e.printStackTrace();
			Event.fireEvent(getPilesParent(), new GameErrorEvent(e));
		}
	}

	private Point2D center(final Node card) {
		final var bounds = card.getBoundsInLocal();
		return hintsLayer.sceneToLocal(card.localToScene(bounds.getCenterX(), bounds.getCenterY()));
	}

	private static List<Node> arrow(final Point2D from, final Point2D to) {
		final double length = from.distance(to);
		if (length < 1.0) {
			return List.of();
		}
		final Color color = Color.rgb(255, 140, 0, 0.85);
		final double headSize = 28.0;
		final Point2D direction = to.subtract(from).normalize();
		final Point2D side = new Point2D(-direction.getY(), direction.getX());
		// the head ends at the target, and the line at the base of the head
		final Point2D base = to.subtract(direction.multiply(headSize));
		final Line line = new Line(from.getX(), from.getY(), base.getX(), base.getY());
		line.setStroke(color);
		line.setStrokeWidth(8.0);
		line.setStrokeLineCap(StrokeLineCap.ROUND);
		final Polygon head = new Polygon(
			to.getX(), to.getY(),
			base.getX() + side.getX() * headSize * 0.6, base.getY() + side.getY() * headSize * 0.6,
			base.getX() - side.getX() * headSize * 0.6, base.getY() - side.getY() * headSize * 0.6);
		head.setFill(color);
		return List.of(line, head);
	}

	protected Parent getPilesParent() {
		return pilesParent;
	}

    private Map<Pile, PileView> pileViewMap = null;

    protected void createPileViews(Parent pilesParent) {
        pileViewMap = new HashMap<>();
        for (var pileCategory : getPatience().getPileCategories()) {
            Node view = pilesParent.lookup("#" + pileCategory.name() + "View");
            if (view instanceof PilesView pv) {
                var pileViews = createPileViews(pileCategory);
                pv.getPiles().addAll(pileViews);
                pileViews.forEach(pileView -> pileViewMap.put(pileView.getPile(), pileView));
            }
        }
        for (var pileName : getPatience().getPileNames()) {
            Node view = pilesParent.lookup("#" + pileName.name() + "View");
            if (view instanceof PileView pv) {
                var pile = getPatience().getPile(pileName);
                pv.setPile(pile);
                pileViewMap.put(pile, pv);
            }
        }
    }

    private void syncPileViews(final Enum<P> category) {
        if (pilesParent.lookup("#" + category.name() + "View") instanceof PilesView pv) {
            final List<PileView> pileViews = new ArrayList<>();
            for (Pile pile : getPatience().getPiles(category)) {
                pileViews.add(pileViewMap.computeIfAbsent(pile, p -> createPileViews(List.of(p)).iterator().next()));
            }
            pv.getPiles().setAll(pileViews);
        }
    }

    protected void registerMouseListeners(Parent pilesParent) {
        pilesParent.setOnMousePressed(e -> guarded(() -> mousePressed(e)));
        pilesParent.setOnMouseDragged(e -> guarded(() -> mouseDragged(e)));
        pilesParent.setOnMouseReleased(e -> guarded(() -> mouseReleased(e)));
    }

    protected Collection<PileView> createPileViews(Collection<Pile> piles) {
        return FxUtil.createPileViews(piles);
    }

    protected Collection<PileView>  createPileViews(Enum<P> category) {
        return createPileViews(getPatience().getPiles(category));
    }

	public Iterator<PileView> getSourcePiles() {
        return topFirst(getPatience().getMoveCardsOperationSourcePiles());
    }

	public Iterator<PileView> getTargetPiles() {
        return topFirst(getPatience().getMoveCardsOperationTargetPiles());
    }

    // piles that overlap are drawn in order, so the last is on top and is the one that is hit
    private Iterator<PileView> topFirst(final Collection<Pile> piles) {
        final List<PileView> views = piles.stream().map(pileViewMap::get).collect(Collectors.toList());
        java.util.Collections.reverse(views);
        return views.iterator();
    }

    //

	private static <T extends Node> T getElementAt(final Iterator<T> nodes, final Point2D scenePoint, final T checkAfter) {
		boolean found = false;
		while (nodes.hasNext()) {
			final T node = nodes.next();
			final Point2D localPoint = getLocalPoint(node, scenePoint);
			//			System.out.println("Checking " + localPoint + " in " + (node instanceof PileView ? ((PileView) node).getPile() : node));
			if (node == checkAfter) {
				found = true;
			} else if (node.isVisible() && node.contains(localPoint)) {
				//				System.out.println("Found it!");
				return node;
			}
		}
		return (found && checkAfter.contains(getLocalPoint(checkAfter, scenePoint)) ? checkAfter : null);
	}

	private static Point2D getLocalPoint(final Node node, final Point2D scenePoint) {
		try {
			return node.getLocalToSceneTransform().inverseTransform(scenePoint);
		} catch (final NonInvertibleTransformException e) {
		}
		return null;
	}

	private PileView getPile(final Point2D scenePoint, final Iterator<PileView> Piles, final PileView checkAfter) {
		return getElementAt(Piles, scenePoint, checkAfter);
	}

	// a press that moves less than this is a tap. It is measured in the scene, so it is the same on screen however the game is scaled
	private static final double TAP_DISTANCE = 12.0;

	private Point2D pressPoint = null;
	private PileView pressedTarget = null;

	// set when the pointer has been further from the press than a tap allows, even if it came back
	private boolean moved = false;

	private boolean isTap(final Point2D scenePoint) {
		return ! moved && pressPoint != null && pressPoint.distance(scenePoint) < TAP_DISTANCE;
	}

	/**
	 * Runs the handling of an input event. A failure is not lost in the event thread, where it can't be seen on a phone,
	 * but is shown by whoever handles the error event, after the dragging has been ended.
	 */
	private void guarded(final Runnable handler) {
		try {
			handler.run();
		} catch (final Throwable e) {
			e.printStackTrace();
			if (dragging != null) {
				dragging.stopDragging(null);
				updateViewOrder(dragging, 0.0);
				dragging = null;
			}
			pressedTarget = null;
			Event.fireEvent(getPilesParent(), new GameErrorEvent(e));
		}
	}

	private PileView dragging = null;

	public void mousePressed(final MouseEvent e) {
		final Point2D scenePoint = getScenePoint(e);
        dragging = getPile(scenePoint, getSourcePiles(), null);
        // System.out.println("mousePressed.dragging=" + dragging);
		pressPoint = scenePoint;
		moved = false;
		// a pile that is only a target can't be dragged from, but can be tapped
		pressedTarget = (dragging == null ? getPile(scenePoint, getTargetPiles(), null) : null);
		if (pressedTarget != null) {
			e.consume();
		}
		if (dragging != null) {
			e.consume();
            dragging.startDragging(scenePoint, null, -1);
            updateHints();
            updateViewOrder(dragging, -1.0);
			updateDragStatus(dragging.getPile(), dragging.getDragPos(), null);
		}
	}

	private void updateViewOrder(Node node, double viewOrder) {
        while (node != getPilesParent()) {
            node.setViewOrder(viewOrder);
            node = node.getParent();
        }
    }

    private Point2D getScenePoint(final MouseEvent e) {
		return new Point2D(e.getSceneX(), e.getSceneY());
	}

	protected boolean canDrag(final Pile pile) {
		return true; // getPatience().canMoveCards(pile, pile.getCardCount() - 1, null);
	}

	private boolean isDragging() {
		return dragging != null;
	}

	public void mouseDragged(final MouseEvent e) {
		if (pressPoint != null && pressPoint.distance(getScenePoint(e)) >= TAP_DISTANCE) {
			moved = true;
		}
		if (isDragging()) {
			e.consume();
			if (canDrag(dragging.getPile())) {
				final Point2D scenePoint = getScenePoint(e);
				dragging.drag(scenePoint);
				final PileView dropping = getPile(scenePoint, getTargetPiles(), dragging);
                // System.out.println("mouseDragged.dropping=" + dropping);
				if (dropping != null) {
					updateDragStatus(dragging.getPile(), dragging.getDragPos(), dropping.getPile());
				}
			}
		}
	}

	public void mouseReleased(final MouseEvent e) {
		final Point2D scenePoint = getScenePoint(e);
		e.consume();
		final PileView dropping = getPile(scenePoint, getTargetPiles(), dragging);
		if (! isDragging() && pressedTarget != null && isTap(scenePoint)) {
			// a tap on a pile that is only a target: move cards to it from the first source that can
			perform(patience.findPilesOperationTo(pressedTarget.getPile()));
		}
		pressedTarget = null;
		if (isDragging()) {
			final Pile source = dragging.getPile();
			int cardCount = source.getCardCount() - dragging.getDragPos();
			final boolean tapped = isTap(scenePoint);
			final Point2D localPoint = getLocalPoint(dragging, scenePoint);
            dragging.stopDragging(localPoint);
            updateViewOrder(dragging, 0.0);
            dragging = null;
            PilesOperation op = null;
			if (tapped) {
                // a tap on a source: move its cards to the first target that accepts them
                if (cardCount <= 1) {
                    cardCount = -1;
                }
                System.out.println("Trying source -(" + cardCount + ")>: " + source);
                op = (source.isEmpty() ? null : patience.findPilesOperation(source, cardCount));
                if (op == null && source.isEmpty()) {
                    // a tap on an empty pile, e.g. the deck: move cards to it from the first source that can,
                    // e.g. turn the waste pile over
                    op = patience.findPilesOperationTo(source);
                }
			} else if (dropping != null && cardCount > 0) {
                System.out.println("Trying source -(" + cardCount + ")> target: " + source + " -> " + dropping.getPile());
                if (dropping.getPile() != source) {
                    op = patience.findPilesOperation(source, cardCount, dropping.getPile(), -1);
                }
                // a drop on the bottom card of the pile the cards come from puts them at the bottom of it
                if (dropping.getPile() == source && dropping.isOverBottomCard(scenePoint, cardCount)) {
                    op = patience.findPilesOperation(source, cardCount, dropping.getPile(), 0);
                }
            }
            perform(op);
            updateHints();
		}
	}

	private void perform(final PilesOperation op) {
		if (op != null) {
			Boolean result = patience.performPilesOperationAndUpdate(op);
			updateHints();
			if (result != null) {
				doFinished(result);
			}
		}
	}

	protected void updateDragStatus(final Pile source, final int sourceCardPos, final Pile target) {
    }

	//

	protected void doFinished(final boolean result) {
		Event.fireEvent(getPilesParent(), new GameFinishedEvent(result));
	}

	//

	protected static NodeAlignment at(final Node relativeTo) { return NodeAlignment.at(relativeTo);}
	protected static NodeAlignment centeredOn(final Node relativeTo) { return NodeAlignment.centeredOn(relativeTo);}

	protected static NodeAlignment above(final Node relativeTo, final double spacing) { return NodeAlignment.above(relativeTo, spacing);}
	protected static NodeAlignment leftOf(final Node relativeTo, final double spacing) { return NodeAlignment.leftOf(relativeTo, spacing);}

	protected static NodeAlignment below(final Node relativeTo, final double spacing) { return NodeAlignment.below(relativeTo, spacing);}
	protected static NodeAlignment rightOf(final Node relativeTo, final double spacing) { return NodeAlignment.rightOf(relativeTo, spacing);}
}
