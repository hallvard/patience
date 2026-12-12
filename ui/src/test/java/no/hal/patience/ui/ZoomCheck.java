package no.hal.patience.ui;

import java.io.File;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Starts the launcher, clicks the tile of the given game number, and writes pictures of the picker, during the zoom and after it. Arguments: the file prefix, the game number, the width and the height. */
public class ZoomCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private void write(Scene scene, String file) {
        try {
            javax.imageio.ImageIO.write(SwingFXUtils.fromFXImage(scene.snapshot(null), null), "png", new File(file));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void start(Stage stage) {
        var args = getParameters().getRaw();
        PatienceLauncher launcher = new PatienceLauncher();
        launcher.start(stage);
        stage.setWidth(Double.parseDouble(args.get(2)));
        stage.setHeight(Double.parseDouble(args.get(3)));
        Scene scene = stage.getScene();
        PauseTransition settle = new PauseTransition(Duration.millis(500));
        settle.setOnFinished(e -> {
            write(scene, args.get(0) + "-picker.png");
            var tiles = scene.getRoot().lookupAll(".button").stream().filter(n -> n instanceof Button b && b.getGraphic() != null).toList();
            System.out.println(tiles.size() + " tiles, root " + scene.getRoot().getClass().getSimpleName());
            ((Button) tiles.get(Integer.parseInt(args.get(1)))).fire();
            PauseTransition mid = new PauseTransition(Duration.millis(110));
            mid.setOnFinished(e2 -> {
                write(scene, args.get(0) + "-zoom.png");
                PauseTransition end = new PauseTransition(Duration.millis(700));
                end.setOnFinished(e3 -> {
                    write(scene, args.get(0) + "-game.png");
                    System.out.println("root after: " + scene.getRoot().getClass().getSimpleName());
                    Platform.exit();
                });
                end.play();
            });
            mid.play();
        });
        settle.play();
    }
}
