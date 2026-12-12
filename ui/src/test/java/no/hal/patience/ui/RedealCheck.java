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

/** Enters a game, presses Redeal and writes pictures before and after. Arguments: file prefix, game number. */
public class RedealCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private static void later(int ms, Runnable r) {
        PauseTransition p = new PauseTransition(Duration.millis(ms));
        p.setOnFinished(e -> r.run());
        p.play();
    }

    private static void write(Scene scene, String file) {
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
        stage.setWidth(900);
        stage.setHeight(650);
        Scene scene = stage.getScene();
        later(300, () -> {
            ((Button) scene.getRoot().lookupAll(".button").stream().filter(n -> n instanceof Button b && b.getGraphic() != null).toList().get(Integer.parseInt(args.get(1)))).fire();
            later(700, () -> {
                write(scene, args.get(0) + "-before.png");
                Button redeal = (Button) scene.getRoot().lookupAll(".button").stream().filter(n -> n instanceof Button b && b.getText() != null && b.getText().startsWith("Redeal")).findFirst().get();
                System.out.println(redeal.getText() + " visible=" + redeal.isVisible());
                ((javafx.scene.control.ToggleButton) scene.getRoot().lookupAll(".toggle-button").iterator().next()).fire();
                redeal.fire();
                later(300, () -> {
                    System.out.println(redeal.getText() + " disabled=" + redeal.isDisabled());
                    write(scene, args.get(0) + "-after.png");
                    Platform.exit();
                });
            });
        });
    }
}
