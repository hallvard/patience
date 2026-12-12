package no.hal.patience.ui;

import java.io.File;
import java.util.List;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Renders each game to a PNG, to check the layout without a device. Arguments: the directory, the width and the height.
 * Run with: java -cp target/classes:target/test-classes:$(cat classpath-file) no.hal.patience.ui.SnapshotApp dir 400 800
 */
public class SnapshotApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        List<String> args = getParameters().getRaw();
        double width = Double.parseDouble(args.get(1)), height = Double.parseDouble(args.get(2));
        PatienceLauncher launcher = new PatienceLauncher();
        Scene scene = new Scene(launcher.createPicker(), width, height);
        stage.setScene(scene);
        stage.show();
        snapshot(scene, new File(args.get(0), "picker.png"), () -> next(launcher, scene, 0, args.get(0)));
    }

    private void next(PatienceLauncher launcher, Scene scene, int num, String dir) {
        if (num >= PatienceLauncher.GAMES.size()) {
            // the message shown when a game is won
            javafx.event.Event.fireEvent(scene.getRoot().lookup("#stacksView"), new no.hal.patience.fx.GameFinishedEvent(true));
            snapshot(scene, new File(dir, "won.png"), () -> {
                // the error shown when handling input fails
                javafx.event.Event.fireEvent(scene.getRoot().lookup("#stacksView"),
                    new no.hal.patience.fx.GameErrorEvent(new IllegalStateException("A test failure, after the cards were removed")));
                snapshot(scene, new File(dir, "error.png"), Platform::exit);
            });
            return;
        }
        var game = PatienceLauncher.GAMES.get(num).get();
        scene.setRoot(launcher.createGame(() -> game));
        if (getParameters().getRaw().size() > 3) {
            // the fourth argument turns the legal moves on
            var board = (javafx.scene.layout.BorderPane) ((javafx.scene.layout.StackPane) scene.getRoot()).getChildren().get(0);
            javafx.event.Event.fireEvent(((no.hal.patience.fx.FitPane) board.getCenter()).getContent(), new no.hal.patience.fx.ShowHintsEvent(true));
        }
        snapshot(scene, new File(dir, game.getGameName() + ".png"), () -> next(launcher, scene, num + 1, dir));
    }

    private void snapshot(Scene scene, File file, Runnable then) {
        // wait for two pulses, so the layout is done
        Platform.runLater(() -> Platform.runLater(() -> {
            try {
                javax.imageio.ImageIO.write(SwingFXUtils.fromFXImage(scene.snapshot(null), null), "png", file);
            } catch (Exception e) {
                e.printStackTrace();
            }
            then.run();
        }));
    }
}
