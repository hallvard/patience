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
        Platform.exit();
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
