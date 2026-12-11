package no.hal.patience.mobile;

import javafx.application.Application;
import javafx.stage.Stage;
import no.hal.patience.ui.PatienceLauncher;

/**
 * Starts the game as a native app, on Android, built with Gluon (GraalVM native image), and on the desktop,
 * with {@code mvn -Pmobile -pl mobile gluonfx:run}. The window is the whole screen, and follows it when it is turned.
 */
public class MobileApp extends Application {

    @Override
    public void start(Stage stage) {
        new PatienceLauncher().start(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
