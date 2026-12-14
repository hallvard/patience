package no.hal.patience.ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.freecell.core.FreeCell;
import no.hal.patience.freecell.fx.FreeCellApp;

/** Selects the variants of FreeCell in the game bar, and checks that each keeps its game. */
public class VariantCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private static <T extends Node> T find(Node node, Class<T> type) {
        if (type.isInstance(node)) {
            return type.cast(node);
        }
        if (node instanceof Parent parent) {
            for (var child : parent.getChildrenUnmodifiable()) {
                T found = find(child, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Override
    public void start(Stage stage) {
        PatienceLauncher launcher = new PatienceLauncher();
        Parent root = launcher.createGame(FreeCellApp::new);
        stage.setScene(new Scene(root, 900, 700));
        stage.show();
        @SuppressWarnings("unchecked")
        ComboBox<String> combo = find(root, ComboBox.class);
        BorderPane board = find(root, BorderPane.class);
        System.out.println("variants " + combo.getItems() + ", selected " + combo.getValue());
        Node first = board.getCenter();
        var game = (FreeCell) PatienceController.of(((FitPane) first).getContent()).getPatience();
        // change the first game, by moving a card to a free cell
        var stack = game.getPiles(FreeCell.PileKinds.stacks).iterator().next();
        var cell = game.getPiles(FreeCell.PileKinds.freeCells).iterator().next();
        game.performPilesOperationAndUpdate(game.findPilesOperation(stack, 1, cell, -1));
        combo.setValue(combo.getItems().get(1));
        Node second = board.getCenter();
        System.out.println("other variant is a different game: " + (second != first));
        combo.setValue(combo.getItems().get(0));
        Node back = board.getCenter();
        var backGame = (FreeCell) PatienceController.of(((FitPane) back).getContent()).getPatience();
        System.out.println("first variant is the same game, with the card still in the cell: " + (back == first && backGame.getPiles(FreeCell.PileKinds.freeCells).iterator().next().getCardCount() == 1));
        Platform.exit();
    }
}
