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
import no.hal.patience.twodownoneup.core.TwoDownOneUp;
import no.hal.patience.twodownoneup.fx.TwoDownOneUpApp;

/** Piles a stack up in TwoDownOneUp and checks that the piles in each row don't overlap. Argument: the picture file. */
public class GrowCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Parent content = new TwoDownOneUpApp().createContent();
        Scene scene = new Scene(content, 1000, 700);
        stage.setScene(scene);
        stage.show();
        var game = (TwoDownOneUp) PatienceController.of(((FitPane) content).getContent()).getPatience();
        var stacks = new ArrayList<>(game.getPiles(TwoDownOneUp.PileKinds.stacks));
        Pile big = stacks.get(1);
        for (int i = 6; i < 12; i++) {
            var cards = stacks.get(i).takeCards(1);
            cards.forEach(c -> c.setFaceDown(false));
            big.addCards(cards);
        }
        PauseTransition p = new PauseTransition(Duration.millis(400));
        p.setOnFinished(e -> {
            int overlaps = 0;
            for (var node : content.lookupAll(".pile-view")) { }
            var views = new ArrayList<PileView>();
            collect(((FitPane) content).getContent(), views);
            for (int i = 0; i + 1 < views.size(); i++) {
                var a = views.get(i);
                var b = views.get(i + 1);
                if (a.getParent() == b.getParent() && a.getLayoutX() + a.getWidth() > b.getLayoutX() + 0.5) {
                    overlaps++;
                    System.out.println("overlap " + a.getLayoutX() + "+" + a.getWidth() + " > " + b.getLayoutX());
                }
            }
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
