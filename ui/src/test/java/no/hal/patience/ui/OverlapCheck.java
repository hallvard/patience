package no.hal.patience.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.hal.patience.PilesOperation;
import no.hal.patience.fx.FitPane;
import no.hal.patience.fx.PatienceApp;
import no.hal.patience.fx.PatienceController;
import no.hal.patience.fx.PileView;

/** Plays random legal moves in a game, and reports when the views of two piles overlap. Arguments: game number, width, height. */
public class OverlapCheck extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private static void collect(Node n, List<PileView> out) {
        if (n instanceof PileView pv) {
            out.add(pv);
        }
        if (n instanceof Parent p) {
            p.getChildrenUnmodifiable().forEach(c -> collect(c, out));
        }
    }

    @Override
    public void start(Stage stage) {
        var args = getParameters().getRaw();
        PatienceApp app = no.hal.patience.ui.PatienceLauncher.GAMES.get(Integer.parseInt(args.get(0))).get();
        if (args.size() > 3) {
            app.setVariant(args.get(3));
        }
        Parent content = app.createContent();
        Scene scene = new Scene(content, Double.parseDouble(args.get(1)), Double.parseDouble(args.get(2)));
        stage.setScene(scene);
        stage.show();
        var controller = PatienceController.of(((FitPane) content).getContent());
        var game = controller.getPatience();
        Random random = new Random(1);
        int overlaps = 0, maxCards = 0;
        for (int step = 0; step < 400 && overlaps < 5; step++) {
            if (step % 100 == 50 && controller.hasRedeals()) {
                controller.redeal();
            }
            var moves = game.findMoves();
            PilesOperation op = null;
            if (! moves.isEmpty() && random.nextInt(4) > 0) {
                var m = moves.get(random.nextInt(moves.size()));
                op = game.findPilesOperation(m.source(), m.cardCount(), m.target(), -1);
            } else {
                var sources = new ArrayList<>(game.getMoveCardsOperationSourcePiles());
                op = game.findPilesOperation(sources.get(random.nextInt(sources.size())), -1);
            }
            if (op != null) {
                game.performPilesOperationAndUpdate(op);
            }
            for (var pile : game) { maxCards = Math.max(maxCards, pile.getCardCount()); }
            content.applyCss();
            content.layout();
            List<PileView> views = new ArrayList<>();
            collect(content, views);
            views.removeIf(v -> ! v.isVisible() || v.getPile() == null || v.getScene() == null);
            for (int i = 0; i < views.size(); i++) {
                for (int j = i + 1; j < views.size(); j++) {
                    var a = views.get(i).localToScene(views.get(i).getLayoutBounds());
                    var b = views.get(j).localToScene(views.get(j).getLayoutBounds());
                    if (a.getWidth() > 0 && b.getWidth() > 0 && a.intersects(b) && Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX()) > 2 && Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY()) > 2) {
                        overlaps++;
                        System.out.println("step " + step + ": overlap " + game.getPileKind(views.get(i).getPile()) + " " + a + " / " + game.getPileKind(views.get(j).getPile()) + " " + b);
                    }
                }
            }
        }
        System.out.println("overlaps: " + overlaps + ", longest pile " + maxCards);
        Platform.exit();
    }
}
