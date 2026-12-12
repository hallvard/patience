package no.hal.patience.ui;

import java.io.File;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.Event;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PileView;
import no.hal.patience.fx.ShowHintsEvent;
import no.hal.patience.idiot.fx.IdiotApp;

/** Renders Idiot with the legal moves on, while the first card of the first stack that has moves is held. Argument: the file. */
public class HeldSnapshot extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new javafx.scene.layout.StackPane(), 1000, 600);
        stage.setScene(scene);
        stage.show();
        hold(scene, 0);
    }

    // holds the card of each of the four stacks in turn, in a new game each time, and writes a file for each
    private void hold(Scene scene, int num) {
        if (num >= 4) {
            Platform.exit();
            return;
        }
        FitPane content = (FitPane) new IdiotApp().createContent();
        scene.setRoot(content);
        content.layout();
        Event.fireEvent(content.getContent(), new ShowHintsEvent(true));
        Platform.runLater(() -> Platform.runLater(() -> {
            PileView stack = ((no.hal.patience.fx.PilesView) content.getContent().lookup("#stacksView")).getPiles().get(num);
            var card = stack.getCards().get(0);
            Point2D p = card.localToScene(card.getBoundsInLocal().getCenterX(), card.getBoundsInLocal().getCenterY());
            Event.fireEvent(content.getContent(), new MouseEvent(MouseEvent.MOUSE_PRESSED, p.getX(), p.getY(), p.getX(), p.getY(),
                MouseButton.PRIMARY, 1, false, false, false, false, true, false, false, true, false, false, null));
            Platform.runLater(() -> Platform.runLater(() -> {
                try {
                    javax.imageio.ImageIO.write(SwingFXUtils.fromFXImage(scene.snapshot(null), null), "png",
                        new File(getParameters().getRaw().get(0) + "-" + num + ".png"));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                hold(scene, num + 1);
            }));
        }));
    }
}
