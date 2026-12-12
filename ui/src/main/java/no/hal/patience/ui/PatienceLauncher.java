package no.hal.patience.ui;

import java.util.List;
import java.util.function.Supplier;

import javafx.application.Application;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import no.hal.patience.allaces.fx.AllAcesApp;
import no.hal.patience.allonboard.fx.AllOnBoardApp;
import no.hal.patience.fourxfour.fx.FourXFourApp;
import no.hal.patience.freecell.fx.FreeCellApp;
import no.hal.patience.fx.GameErrorEvent;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.GameFinishedEvent;
import no.hal.patience.fx.ShowHintsEvent;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.idiot.fx.IdiotApp;
import no.hal.patience.solitaire.fx.SolitaireApp;
import no.hal.patience.twodownoneup.fx.TwoDownOneUpApp;

/**
 * Lets the player choose between the games, and shows the chosen game below a bar with buttons for going back and for a new game.
 * The window has no fixed size, so it fills the screen on a phone and follows rotation.
 */
public class PatienceLauncher extends Application {

    public static final List<Supplier<PatienceApp>> GAMES = List.of(
        SolitaireApp::new, FreeCellApp::new, IdiotApp::new, AllAcesApp::new,
        AllOnBoardApp::new, TwoDownOneUpApp::new, FourXFourApp::new);

    private Scene scene;

    @Override
    public void start(final Stage stage) {
        scene = new Scene(createPicker());
        stage.setScene(scene);
        stage.show();
    }

    /** A startup error is shown in the window, since on a phone it is otherwise a black screen. */
    private Parent guarded(final Supplier<Parent> factory) {
        try {
            return factory.get();
        } catch (final Throwable e) {
            e.printStackTrace();
            return PatienceApp.failureContent(e);
        }
    }

    public Parent createPicker() {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(24));
        for (var factory : GAMES) {
            PatienceApp game = factory.get();
            Button button = new Button(game.getGameName());
            button.setMaxWidth(Double.MAX_VALUE);
            button.setMinHeight(56);
            button.setStyle("-fx-font-size: 20px;");
            button.setOnAction(e -> scene.setRoot(guarded(() -> createGame(factory))));
            box.getChildren().add(button);
        }
        box.setMaxWidth(420);
        BorderPane root = new BorderPane(box);
        return guarded(() -> root);
    }

    public Parent createGame(final Supplier<PatienceApp> factory) {
        PatienceApp game = factory.get();
        BorderPane board = new BorderPane();
        StackPane root = new StackPane(board);
        ToggleButton hints = new ToggleButton("?");
        Runnable showHints = () -> {
            // the new game is told whether to show the legal moves
            if (board.getCenter() instanceof FitPane pane) {
                Event.fireEvent(pane.getContent(), new ShowHintsEvent(hints.isSelected()));
            }
        };
        Runnable restart = () -> {
            root.getChildren().retainAll(board);
            board.setCenter(guarded(game::createContent));
            showHints.run();
        };
        Runnable giveUp = () -> scene.setRoot(createPicker());

        Button games = new Button("Games");
        Button newGame = new Button("New game");
        for (var button : List.of(games, newGame, hints)) {
            button.setMinHeight(44);
        }
        hints.setMinWidth(44);
        hints.setTooltip(new Tooltip("Show the legal moves"));
        games.setOnAction(e -> giveUp.run());
        newGame.setOnAction(e -> restart.run());
        hints.setOnAction(e -> showHints.run());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(8, games, spacer, newGame, hints);
        bar.setPadding(new Insets(6));
        board.setTop(bar);
        restart.run();

        // the controller fires this event from the piles when the game is finished
        root.addEventHandler(GameFinishedEvent.GAME_FINISHED, e -> {
            root.getChildren().retainAll(board);
            root.getChildren().add(createFinishedMessage(e.isWon(), restart, giveUp));
        });
        root.addEventHandler(GameErrorEvent.GAME_ERROR, e -> {
            root.getChildren().retainAll(board);
            root.getChildren().add(createErrorMessage(e.getError(), () -> root.getChildren().retainAll(board), restart, giveUp));
        });
        return root;
    }

    /** Shows the error with its stack trace in the window, since on a phone there is nowhere else to read it. */
    private Parent createErrorMessage(final Throwable error, final Runnable close, final Runnable restart, final Runnable giveUp) {
        Label label = new Label("Something went wrong");
        label.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        TextArea text = new TextArea(PatienceApp.stackTrace(error));
        text.setEditable(false);
        text.setWrapText(true);
        VBox.setVgrow(text, Priority.ALWAYS);
        Button closeButton = new Button("Close");
        Button again = new Button("New game");
        Button games = new Button("Games");
        for (var button : List.of(closeButton, again, games)) {
            button.setMinHeight(44);
        }
        closeButton.setOnAction(e -> close.run());
        again.setOnAction(e -> restart.run());
        games.setOnAction(e -> giveUp.run());
        VBox box = new VBox(10, label, text, new HBox(8, closeButton, again, games));
        box.setPadding(new Insets(16));
        box.setStyle("-fx-background-color: rgba(0, 0, 0, 0.8);");
        return box;
    }

    private Parent createFinishedMessage(final boolean won, final Runnable restart, final Runnable giveUp) {
        Label label = new Label(won ? "You won!" : "No more moves");
        label.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: white;");
        Button again = new Button("New game");
        Button games = new Button("Games");
        for (var button : List.of(again, games)) {
            button.setMinHeight(56);
            button.setMinWidth(140);
            button.setStyle("-fx-font-size: 18px;");
        }
        again.setOnAction(e -> restart.run());
        games.setOnAction(e -> giveUp.run());
        VBox box = new VBox(20, label, new HBox(12, again, games));
        box.setAlignment(Pos.CENTER);
        ((HBox) box.getChildren().get(1)).setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
        return box;
    }

    public static void main(final String[] args) {
        launch(args);
    }
}
