package no.hal.patience.ui;

import java.io.File;
import java.util.ArrayList;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;
import no.hal.patience.Pile;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;
import no.hal.patience.fan.core.Fan;
import no.hal.patience.fan.fx.FanApp;

/** Piles a stack up in Fan and checks that the piles in each row don't overlap. Argument: the picture file. */
public class FanGrowCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Parent content = new FanApp().createContent();
        Scene scene = new Scene(content, 1000, 700);
        stage.setScene(scene);
        stage.show();
        PauseTransition first = new PauseTransition(Duration.millis(500));
        first.setOnFinished(ev -> {
            var game = (Fan) PatienceController.of(((FitPane) content).getContent()).getPatience();
            var fansList = new java.util.ArrayList<>(game.getPiles(Fan.PileKinds.fans));
            var root = ((FitPane) content).getContent();
            System.out.println("before: prefH=" + root.prefHeight(-1) + " prefW=" + root.prefWidth(-1) + " scale=" + root.getScaleX());
            for (int i = 6; i < 13; i++) {
                var cards = fansList.get(i).takeCards(4);
                fansList.get(i - 6).addCards(cards);
            }
            // plays real moves, as in a game, a few at a time
            for (int n = 0; n < 6; n++) {
                var moves = game.findMoves();
                if (moves.isEmpty()) {
                    break;
                }
                var m = moves.get(0);
                System.out.println("move " + m.cardCount() + " cards");
                game.performPilesOperationAndUpdate(game.findPilesOperation(m.source(), m.cardCount(), m.target(), -1));
            }
        });
        first.play();
        PauseTransition p = new PauseTransition(Duration.millis(1000));
        p.setOnFinished(e -> {
            int overlaps = 0;
            for (var node : content.lookupAll(".pile-view")) { }
            var views = new ArrayList<PileView>();
            collect(((FitPane) content).getContent(), views);
            for (int i = 0; i + 1 < views.size(); i++) {
                var a = views.get(i);
                var b = views.get(i + 1);
                if (a.getParent() == b.getParent() && a.getLayoutY() == b.getLayoutY() && Math.abs(b.getLayoutX() - a.getLayoutX() - a.getWidth() - 20) > 0.5) {
                    System.out.println("gap " + a.getLayoutX() + "+" + a.getWidth() + " -> " + b.getLayoutX());
                }
                if (a.getParent() == b.getParent() && a.getLayoutY() == b.getLayoutY() && a.getLayoutX() + a.getWidth() > b.getLayoutX() + 0.5) {
                    overlaps++;
                    System.out.println("overlap " + a.getLayoutX() + "+" + a.getWidth() + " > " + b.getLayoutX());
                }
            }
            { var root = ((FitPane) content).getContent(); System.out.println("after: prefH=" + root.prefHeight(-1) + " prefW=" + root.prefWidth(-1) + " scale=" + root.getScaleX()); }
            System.out.println("overlaps: " + overlaps);
            try {
                javax.imageio.ImageIO.write(SwingFXUtils.fromFXImage(scene.snapshot(null), null), "png", new File(getParameters().getRaw().get(0)));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            Platform.exit();
        });
        p.play();
    }

    private static void collect(javafx.scene.Node node, java.util.List<PileView> views) {
        if (node instanceof PileView v) {
            views.add(v);
        } else if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(c -> collect(c, views));
        }
    }
}
