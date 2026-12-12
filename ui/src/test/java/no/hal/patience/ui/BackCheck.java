package no.hal.patience.ui;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Enters a game, goes back, and checks that the picker and the game shown again have the same ongoing game. */
public class BackCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private static void later(int ms, Runnable r) {
        PauseTransition p = new PauseTransition(Duration.millis(ms));
        p.setOnFinished(e -> r.run());
        p.play();
    }

    private static Button tile(Scene scene, int i) {
        return (Button) scene.getRoot().lookupAll(".button").stream().filter(n -> n instanceof Button b && b.getGraphic() != null).toList().get(i);
    }

    @Override
    public void start(Stage stage) {
        PatienceLauncher launcher = new PatienceLauncher();
        launcher.start(stage);
        stage.setWidth(800);
        stage.setHeight(600);
        Scene scene = stage.getScene();
        later(300, () -> {
            tile(scene, 2).fire();
            later(600, () -> {
                Node first = scene.getRoot().lookup("#deckView");
                // new game, then back
                ((Button) scene.getRoot().lookupAll(".button").stream().filter(n -> n instanceof Button b && "New game".equals(b.getText())).findFirst().get()).fire();
                Node second = scene.getRoot().lookup("#deckView");
                System.out.println("new game gives new view: " + (first != second));
                ((Button) scene.getRoot().lookupAll(".button").stream().filter(n -> n instanceof Button b && b.getGraphic() != null && b.getText() == null).findFirst().get()).fire();
                later(300, () -> {
                    Node inPicker = scene.getRoot().lookup("#deckView");
                    System.out.println("picker shows the ongoing game: " + (scene.getRoot().lookupAll("#deckView").contains(second)));
                    tile(scene, 2).fire();
                    later(600, () -> {
                        System.out.println("zoom shows the same: " + (scene.getRoot().lookup("#deckView") == second));
                        Platform.exit();
                    });
                });
            });
        });
    }
}
