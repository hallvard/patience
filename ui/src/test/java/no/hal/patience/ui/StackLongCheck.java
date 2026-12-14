package no.hal.patience.ui;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;
import no.hal.patience.Card;
import no.hal.patience.Pile;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceController;

/** Moves cards on to the first stack of a game, so it is long, and writes a picture. Arguments: game number, width, height, extra cards, file. */
public class StackLongCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        var args = getParameters().getRaw();
        PatienceApp app = PatienceLauncher.GAMES.get(Integer.parseInt(args.get(0))).get();
        Parent content = app.createContent();
        Scene scene = new Scene(content, Double.parseDouble(args.get(1)), Double.parseDouble(args.get(2)));
        stage.setScene(scene);
        stage.show();
        var patience = PatienceController.of(((FitPane) content).getContent()).getPatience();
        List<Pile> piles = new ArrayList<>();
        patience.forEach(piles::add);
        Pile first = null;
        for (Pile pile : patience) {
            if (pile.getCardCount() > 0 && first == null && patience.getPileKind(pile).name().equals(args.get(5))) {
                first = pile;
            }
        }
        PauseTransition first0 = new PauseTransition(Duration.millis(500));
        final Pile firstPile = first;
        first0.setOnFinished(ev -> {
            Pile first1 = firstPile;
        int extra = Integer.parseInt(args.get(3));
        List<Card> moved = new ArrayList<>();
        for (Pile pile : piles) {
            while (pile != first1 && pile.getCardCount() > 1 && moved.size() < extra && patience.getPileKind(pile).name().equals(args.get(6))) {
                moved.addAll(pile.takeCards(1));
            }
        }
        moved.forEach(c -> c.setFaceDown(false));
        first1.clearConstraints();
        first1.addCards(moved);
        });
        first0.play();
        PauseTransition p = new PauseTransition(Duration.millis(1200));
        p.setOnFinished(e -> {
            var fc = ((FitPane) content).getContent();
            System.out.println("pref " + fc.prefWidth(-1) + "x" + fc.prefHeight(-1) + " size " + ((javafx.scene.layout.Region) fc).getWidth() + "x" + ((javafx.scene.layout.Region) fc).getHeight() + " scale " + fc.getScaleX() + " layoutY " + fc.getLayoutY());
            try {
                javax.imageio.ImageIO.write(SwingFXUtils.fromFXImage(scene.snapshot(null), null), "png", new File(args.get(4)));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            Platform.exit();
        });
        p.play();
    }
}
