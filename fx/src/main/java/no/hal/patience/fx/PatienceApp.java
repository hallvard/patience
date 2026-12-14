package no.hal.patience.fx;

import java.io.PrintWriter;
import java.io.StringWriter;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

/**
 * A game as an application. A game builds its content in code, in {@link #createContent()}.
 */
public abstract class PatienceApp extends Application {

    @Override
    public void start(final Stage primaryStage) {
        show(primaryStage);
    }

    /**
     * Shows the game in the stage. The scene has no fixed size, so it fills the screen on a phone and follows rotation.
     * A failure is shown in the window, since on a phone a startup error is otherwise a black screen.
     */
    public void show(final Stage stage) {
        stage.setScene(createScene());
        stage.show();
    }

    public Scene createScene() {
        final Scene scene = new Scene(restartedContent());
        // Escape restarts the game
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                scene.setRoot(restartedContent());
            }
        });
        return scene;
    }

    private Parent restartedContent() {
        try {
            return createContent();
        } catch (final Throwable e) {
            e.printStackTrace();
            return failureContent(e);
        }
    }

    public static String stackTrace(final Throwable e) {
        final StringWriter writer = new StringWriter();
        e.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }

    public static Parent failureContent(final Throwable e) {
        final TextArea text = new TextArea(stackTrace(e));
        text.setEditable(false);
        text.setWrapText(true);
        return text;
    }

    /** Creates the content, with a new game. */
    public abstract Parent createContent();

    /**
     * The names of the variants of the game, which are played with the same rules except for some detail, or empty if there is only one.
     * {@link #createContent()} creates the game of the selected variant, which is the first one until another is selected.
     */
    public java.util.List<String> getVariants() {
        return java.util.List.of();
    }

    private String variant = null;

    /** The selected variant, or null if the game has no variants. */
    public String getVariant() {
        return (variant != null ? variant : getVariants().isEmpty() ? null : getVariants().get(0));
    }

    public void setVariant(final String variant) {
        this.variant = variant;
    }

    /** The name of the game, shown in menus. */
    public String getGameName() {
        final String name = getClass().getSimpleName();
        final int pos = name.indexOf("App");
        return (pos > 0 ? name.substring(0, pos) : name);
    }

    public static void main(final String[] args) {
        launch(args);
    }
}
