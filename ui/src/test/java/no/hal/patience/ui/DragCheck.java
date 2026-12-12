package no.hal.patience.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PileView;

/** Plays the first legal move found in each game with mouse events, and reports whether the piles changed. */
public class DragCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private static MouseEvent mouse(javafx.event.EventType<MouseEvent> type, Point2D p, int clicks) {
        return new MouseEvent(type, p.getX(), p.getY(), p.getX(), p.getY(), MouseButton.PRIMARY, clicks,
            false, false, false, false, true, false, false, true, false, false, null);
    }

    private static void collect(Node n, List<PileView> out) {
        if (n instanceof PileView pv) {
            out.add(pv);
        }
        if (n instanceof Parent p) {
            p.getChildrenUnmodifiable().forEach(c -> collect(c, out));
        }
    }

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new javafx.scene.layout.StackPane(), 1000, 700);
        stage.setScene(scene);
        stage.show();
        for (Supplier<PatienceApp> factory : PatienceLauncher.GAMES) {
            PatienceApp game = factory.get();
            Parent content = game.createContent();
            scene.setRoot(content);
            content.applyCss();
            content.layout();
            Platform.runLater(() -> {});
            check(game.getGameName(), content);
        }
        for (Supplier<PatienceApp> factory : PatienceLauncher.GAMES) {
            cancelCheck(scene, factory.get());
        }
        tapCheck(scene);
        syncCheck(scene);
        Platform.exit();
    }

    /** Drags from sources whose tap would move something, and cancels by releasing outside the piles, or back where the drag started. */
    private void cancelCheck(Scene scene, PatienceApp game) {
        Parent content = game.createContent();
        scene.setRoot(content);
        content.layout();
        Node target = ((no.hal.patience.fx.FitPane) content).getContent();
        var patience = no.hal.patience.fx.PatienceController.of(target).getPatience();
        List<PileView> views = new ArrayList<>();
        collect(content, views);
        int tried = 0, moved = 0;
        for (PileView from : views) {
            if (from.getPile() == null || from.getPile().isEmpty() || patience.findPilesOperation(from.getPile(), -1) == null) {
                continue;
            }
            var last = from.getCards().get(from.getCards().size() - 1);
            Point2D start = last.localToScene(last.getBoundsInLocal().getCenterX(), last.getBoundsInLocal().getCenterY());
            String before = patience.toString();
            // released outside everything
            Point2D outside = new Point2D(-100, -100);
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_PRESSED, start, 1));
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_DRAGGED, outside, 1));
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_RELEASED, outside, 1));
            // released close to where it was pressed, after being far away
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_PRESSED, start, 1));
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_DRAGGED, outside, 1));
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_DRAGGED, start.add(3, 3), 1));
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_RELEASED, start.add(3, 3), 1));
            tried++;
            if (! before.equals(patience.toString())) {
                moved++;
            }
        }
        System.out.println(game.getGameName() + ": cancelled " + tried + " drags, " + moved + " moved something");
    }

    /** Deals the deck by tapping it until it is empty, then taps the empty deck, which should turn the waste pile over. */
    private void tapCheck(Scene scene) {
        Parent content = new no.hal.patience.idiot.fx.IdiotApp().createContent();
        scene.setRoot(content);
        content.layout();
        List<PileView> views = new ArrayList<>();
        collect(content, views);
        PileView deck = views.stream().filter(v -> "deckView".equals(v.getId())).findFirst().get();
        PileView waste = views.stream().filter(v -> "deck2View".equals(v.getId())).findFirst().get();
        Node target = ((no.hal.patience.fx.FitPane) content).getContent();
        for (int i = 0; i < 30 && ! deck.getPile().isEmpty(); i++) {
            click(target, deck, 1);
        }
        int wasteCards = waste.getPile().getCardCount();
        click(target, deck, 1);
        System.out.println("Tap on the empty deck: deck " + deck.getPile().getCardCount() + ", waste " + waste.getPile().getCardCount() + " (waste was " + wasteCards + ")");
    }

    /** Plays random taps and drags in each game, and checks after each step that every pile view shows the cards of its pile. */
    private void syncCheck(Scene scene) {
        for (Supplier<PatienceApp> factory : PatienceLauncher.GAMES) {
            String name = factory.get().getGameName();
            int problems = 0, steps = 0;
            for (int seed = 0; seed < 40 && problems < 3; seed++) {
                java.util.Random random = new java.util.Random(seed);
                Parent content = factory.get().createContent();
                scene.setRoot(content);
                content.layout();
                List<PileView> views = new ArrayList<>();
                collect(content, views);
                views.removeIf(v -> v.getPile() == null);
                Node target = ((no.hal.patience.fx.FitPane) content).getContent();
                for (int step = 0; step < 150; step++) {
                    PileView from = views.get(random.nextInt(views.size()));
                    var cards = from.getCards();
                    var card = cards.get(random.nextInt(cards.size()));
                    Point2D start = card.localToScene(card.getBoundsInLocal().getCenterX(), card.getBoundsInLocal().getCenterY());
                    Event.fireEvent(target, mouse(MouseEvent.MOUSE_PRESSED, start, 1));
                    Point2D end = start;
                    if (random.nextBoolean()) {
                        PileView to = views.get(random.nextInt(views.size()));
                        var tc = to.getCards().get(to.getCards().size() - 1);
                        end = tc.localToScene(tc.getBoundsInLocal().getCenterX(), tc.getBoundsInLocal().getCenterY());
                        Event.fireEvent(target, mouse(MouseEvent.MOUSE_DRAGGED, end, 1));
                    }
                    Event.fireEvent(target, mouse(MouseEvent.MOUSE_RELEASED, end, 1));
                    steps++;
                    content.layout();
                    for (PileView view : views) {
                        var pile = view.getPile();
                        int expected = Math.max(1, pile.getCardCount());
                        if (view.getCards().size() != expected || view.getChildrenUnmodifiable().size() != expected
                            || view.getChildrenUnmodifiable().stream().anyMatch(c -> c.getParent() != view)
                            || view.getCardNames().size() != expected) {
                            problems++;
                            System.out.println(name + " seed " + seed + " step " + step + ": " + pile + " but the view has "
                                + view.getCards().size() + " cards and " + view.getChildrenUnmodifiable().size() + " children, names " + view.getCardNames());
                            break;
                        }
                    }
                    if (problems > 0 && steps > 0 && problems >= 3) {
                        break;
                    }
                }
            }
            System.out.println(name + " sync: " + steps + " steps, " + problems + " problems");
        }
    }

    private void click(Node target, PileView view, int clicks) {
        content(view);
        var card = view.getCards().get(view.getCards().size() - 1);
        Point2D p = card.localToScene(card.getBoundsInLocal().getCenterX(), card.getBoundsInLocal().getCenterY());
        Event.fireEvent(target, mouse(MouseEvent.MOUSE_PRESSED, p, clicks));
        Event.fireEvent(target, mouse(MouseEvent.MOUSE_RELEASED, p, clicks));
    }

    private void content(PileView view) {
        view.getScene().getRoot().layout();
    }

    private void check(String name, Parent content) {
        content.layout();
        List<PileView> views = new ArrayList<>();
        collect(content, views);
        PileView root = null;
        // the controller registered its handlers on the piles parent, which is below the FitPane
        Node target = ((no.hal.patience.fx.FitPane) content).getContent();
        int tried = 0, worked = 0;
        for (PileView from : views) {
            if (from.getPile() == null || from.getPile().isEmpty()) {
                continue;
            }
            for (PileView to : views) {
                if (to == from || to.getPile() == null) {
                    continue;
                }
                var cards = from.getCards();
                var last = cards.get(cards.size() - 1);
                Point2D start = last.localToScene(last.getBoundsInLocal().getCenterX(), last.getBoundsInLocal().getCenterY());
                var tb = to.getCards().get(to.getCards().size() - 1);
                Point2D end = tb.localToScene(tb.getBoundsInLocal().getCenterX(), tb.getBoundsInLocal().getCenterY());
                int before = from.getPile().getCardCount(), toBefore = to.getPile().getCardCount();
                Event.fireEvent(target, mouse(MouseEvent.MOUSE_PRESSED, start, 1));
                Event.fireEvent(target, mouse(MouseEvent.MOUSE_DRAGGED, new Point2D((start.getX() + end.getX()) / 2, (start.getY() + end.getY()) / 2), 1));
                Event.fireEvent(target, mouse(MouseEvent.MOUSE_DRAGGED, end, 1));
                Event.fireEvent(target, mouse(MouseEvent.MOUSE_RELEASED, end, 1));
                tried++;
                if (from.getPile().getCardCount() != before || to.getPile().getCardCount() != toBefore) {
                    worked++;
                    System.out.println(name + ": moved " + before + "->" + from.getPile().getCardCount() + " and " + toBefore + "->" + to.getPile().getCardCount());
                    break;
                }
            }
            if (worked > 0) {
                break;
            }
        }
        System.out.println(name + ": tried " + tried + " drags, " + worked + " changed something");
    }
}
