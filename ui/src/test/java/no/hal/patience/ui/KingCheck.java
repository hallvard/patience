package no.hal.patience.ui;

import java.util.ArrayList;
import java.util.List;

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
import no.hal.patience.Card;
import no.hal.patience.CardKind;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;
import no.hal.patience.fan.core.Fan;
import no.hal.patience.fan.fx.FanApp;

/** Drags a king on top of a fan to the bottom card of the same fan, and to the top card, with mouse events. */
public class KingCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private static MouseEvent mouse(javafx.event.EventType<MouseEvent> type, Point2D p) {
        return new MouseEvent(type, p.getX(), p.getY(), p.getX(), p.getY(), MouseButton.PRIMARY, 1,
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

    private static Point2D center(Node card) {
        return card.localToScene(card.getBoundsInLocal().getCenterX(), card.getBoundsInLocal().getCenterY());
    }

    @Override
    public void start(Stage stage) {
        Parent content = new FanApp().createContent();
        Scene scene = new Scene(content, 1000, 700);
        stage.setScene(scene);
        stage.show();
        Node target = ((FitPane) content).getContent();
        var game = (Fan) PatienceController.of(target).getPatience();
        var fan = new ArrayList<>(game.getPiles(Fan.PileKinds.fans)).get(0);
        fan.setAllCards(List.of(new Card(CardKind.S5), new Card(CardKind.D3), new Card(CardKind.HK)));
        content.layout();
        List<PileView> views = new ArrayList<>();
        collect(content, views);
        PileView view = views.stream().filter(v -> v.getPile() == fan).findFirst().get();
        for (String where : List.of("top card", "bottom card")) {
            var cards = view.getCards();
            Point2D start = center(cards.get(cards.size() - 1));
            Point2D end = center(cards.get(where.equals("top card") ? 1 : 0)).add(where.equals("top card") ? 0 : -15, 0);
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_PRESSED, start));
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_DRAGGED, start.add(40, 40)));
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_DRAGGED, end));
            Event.fireEvent(target, mouse(MouseEvent.MOUSE_RELEASED, end));
            content.layout();
            System.out.println("dropped on " + where + ": " + fan);
        }
        Platform.exit();
    }
}
