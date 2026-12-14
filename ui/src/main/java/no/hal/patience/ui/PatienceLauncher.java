package no.hal.patience.ui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javafx.application.Application;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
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
import no.hal.patience.castle.fx.CastleApp;
import no.hal.patience.nestor.fx.NestorApp;
import no.hal.patience.maja.fx.MajaApp;
import no.hal.patience.terrassen.fx.TerrassenApp;
import no.hal.patience.arresten.fx.ArrestenApp;
import no.hal.patience.romeo.fx.RomeoApp;
import no.hal.patience.fan.fx.FanApp;
import no.hal.patience.freecell.fx.FreeCellApp;
import no.hal.patience.fx.GameErrorEvent;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.GameFinishedEvent;
import no.hal.patience.fx.ShowHintsEvent;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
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
        AllOnBoardApp::new, TwoDownOneUpApp::new, FanApp::new, CastleApp::new, NestorApp::new, MajaApp::new, TerrassenApp::new, ArrestenApp::new, RomeoApp::new, FourXFourApp::new);

    private Scene scene;

    /** One ongoing game of each kind, shown scaled down in the picker, and in full size when zoomed into. */
    private static class Slot {
        final PatienceApp app;
        // a game with variants has an ongoing game of each variant, which is kept when another variant is selected
        final Map<String, Parent> contents = new HashMap<>();
        String variant;
        Slot(final PatienceApp app) {
            this.app = app;
            this.variant = app.getVariant();
        }
        /** The ongoing game is done with, so a new one is started when it is next shown. */
        void reset() {
            contents.remove(variant);
        }
    }

    private final List<Slot> slots = GAMES.stream().map(factory -> new Slot(factory.get())).toList();
    private boolean showingHints = false;

    private Parent content(final Slot slot) {
        Parent content = slot.contents.get(slot.variant);
        if (content == null) {
            slot.app.setVariant(slot.variant);
            content = guarded(slot.app::createContent);
            slot.contents.put(slot.variant, content);
        }
        return content;
    }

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

    private static final double TILE_WIDTH = 280, TILE_HEIGHT = 170;

    /**
     * A tile for each game, with a real game, scaled down, which is the game that is zoomed in to when the tile is clicked.
     * The tiles wrap to the width of the window, and scroll if they don't fit.
     */
    public Parent createPicker() {
        FlowPane tiles = new FlowPane(16, 16);
        tiles.setAlignment(Pos.TOP_CENTER);
        tiles.setPadding(new Insets(16));
        for (Slot slot : slots) {
            PatienceApp game = slot.app;
            // the preview is the ongoing game, with the mouse switched off, and clipped to the tile
            StackPane preview = new StackPane(content(slot));
            preview.setMinSize(TILE_WIDTH, TILE_HEIGHT);
            preview.setPrefSize(TILE_WIDTH, TILE_HEIGHT);
            preview.setMaxSize(TILE_WIDTH, TILE_HEIGHT);
            preview.setClip(new Rectangle(TILE_WIDTH, TILE_HEIGHT));
            preview.setMouseTransparent(true);
            Button tile = new Button(game.getGameName(), preview);
            tile.setContentDisplay(ContentDisplay.TOP);
            tile.setStyle("-fx-font-size: 18px;");
            tile.setOnAction(e -> zoomInto(preview, slot));
            // a press that moved is a scroll, not a tap
            final double[] pressed = new double[2];
            tile.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, e -> {
                pressed[0] = e.getScreenX();
                pressed[1] = e.getScreenY();
            });
            tile.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, e -> {
                if (Math.hypot(e.getScreenX() - pressed[0], e.getScreenY() - pressed[1]) > 12) {
                    tile.disarm();
                }
            });
            tiles.getChildren().add(tile);
        }
        ScrollPane scroll = new ScrollPane(tiles);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        return scroll;
    }

    /** Shows the game from the preview, which grows from the size and place of the preview to fill the window. */
    private void zoomInto(final Node preview, final Slot slot) {
        final Parent picker = scene.getRoot();
        final Bounds tile = preview.localToScene(preview.getBoundsInLocal());
        // the picker stays as a picture behind the game, while it grows
        final ImageView background = new ImageView(picker.snapshot(null, null));
        final Parent gameRoot = guarded(() -> createGame(slot));
        final StackPane stack = new StackPane(background, gameRoot);
        final double width = scene.getWidth(), height = scene.getHeight();
        gameRoot.setScaleX(tile.getWidth() / width);
        gameRoot.setScaleY(tile.getHeight() / height);
        gameRoot.setTranslateX(tile.getCenterX() - width / 2.0);
        gameRoot.setTranslateY(tile.getCenterY() - height / 2.0);
        scene.setRoot(stack);
        final ScaleTransition scale = new ScaleTransition(Duration.millis(280), gameRoot);
        scale.setToX(1.0);
        scale.setToY(1.0);
        final TranslateTransition move = new TranslateTransition(Duration.millis(280), gameRoot);
        move.setToX(0.0);
        move.setToY(0.0);
        final ParallelTransition zoom = new ParallelTransition(scale, move);
        zoom.setInterpolator(Interpolator.EASE_OUT);
        zoom.setOnFinished(e -> {
            stack.getChildren().remove(gameRoot);
            scene.setRoot(gameRoot);
        });
        zoom.play();
    }

    public Parent createGame(final Supplier<PatienceApp> factory) {
        return createGame(new Slot(factory.get()));
    }

    /** Shows the ongoing game of the slot, which is moved here from the picker. */
    private Parent createGame(final Slot slot) {
        BorderPane board = new BorderPane();
        StackPane root = new StackPane(board);
        ToggleButton hints = new ToggleButton("?");
        hints.setSelected(showingHints);
        Runnable showHints = () -> {
            // the new game is told whether to show the legal moves
            showingHints = hints.isSelected();
            if (board.getCenter() instanceof FitPane pane) {
                Event.fireEvent(pane.getContent(), new ShowHintsEvent(hints.isSelected()));
            }
        };
        // only games with rounds have this, with the number of rounds left
        Button redeal = new Button();
        // a won game is only announced here, in the middle of the bar
        Label done = new Label();
        done.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        done.setMaxWidth(Double.MAX_VALUE);
        done.setAlignment(Pos.CENTER);
        HBox.setHgrow(done, Priority.ALWAYS);
        Runnable updateRedeal = () -> {
            var controller = (board.getCenter() instanceof FitPane pane ? PatienceController.of(pane.getContent()) : null);
            boolean has = controller != null && controller.hasRedeals();
            int left = (has ? controller.getRedealsLeft() : 0);
            redeal.setManaged(has);
            redeal.setVisible(has);
            redeal.setText("Redeal (" + left + ")");
        };
        redeal.setOnAction(e -> {
            if (board.getCenter() instanceof FitPane pane && PatienceController.of(pane.getContent()) != null) {
                PatienceController.of(pane.getContent()).redeal();
                updateRedeal.run();
            }
        });
        Runnable restart = () -> {
            root.getChildren().retainAll(board);
            done.setText("");
            slot.reset();
            board.setCenter(content(slot));
            showHints.run();
            updateRedeal.run();
        };
        Runnable start = () -> {
            board.setCenter(content(slot));
            showHints.run();
            updateRedeal.run();
        };
        Runnable giveUp = () -> scene.setRoot(createPicker());

        // the usual back button: a drawn chevron, so it does not depend on fonts
        javafx.scene.shape.Polyline chevron = new javafx.scene.shape.Polyline(10, 0, 0, 10, 10, 20);
        chevron.setStroke(javafx.scene.paint.Color.DARKSLATEGRAY);
        chevron.setStrokeWidth(3);
        chevron.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        chevron.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        Button games = new Button(null, chevron);
        games.setTooltip(new Tooltip("Back to the games"));
        Button newGame = new Button("New game");
        redeal.setManaged(false);
        redeal.setVisible(false);
        for (var button : List.of(games, newGame, hints, redeal)) {
            button.setMinHeight(44);
        }
        hints.setMinWidth(44);
        games.setMinWidth(44);
        hints.setTooltip(new Tooltip("Show the legal moves"));
        games.setOnAction(e -> giveUp.run());
        newGame.setOnAction(e -> restart.run());
        hints.setOnAction(e -> showHints.run());
        // only games with variants have this, and each variant keeps its game
        ComboBox<String> variants = new ComboBox<>();
        variants.getItems().setAll(slot.app.getVariants());
        variants.setValue(slot.variant);
        variants.setMinHeight(44);
        variants.setManaged(! slot.app.getVariants().isEmpty());
        variants.setVisible(! slot.app.getVariants().isEmpty());
        variants.setOnAction(e -> {
            if (variants.getValue() != null && ! variants.getValue().equals(slot.variant)) {
                slot.variant = variants.getValue();
                root.getChildren().retainAll(board);
                done.setText("");
                start.run();
            }
        });
        HBox bar = new HBox(8, games, variants, done, redeal, newGame, hints);
        bar.setPadding(new Insets(6));
        board.setTop(bar);
        start.run();

        // the controller fires this event from the piles when the game is finished
        root.addEventHandler(GameFinishedEvent.GAME_FINISHED, e -> {
            // a finished game is not kept, the next one is started when the game is shown again
            slot.reset();
            if (e.isWon()) {
                done.setText("Done!");
            } else {
                root.getChildren().retainAll(board);
                root.getChildren().add(createFinishedMessage(false, restart, giveUp));
            }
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
