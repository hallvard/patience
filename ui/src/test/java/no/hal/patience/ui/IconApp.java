package no.hal.patience.ui;

import java.io.File;
import java.util.List;
import java.util.Random;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import no.hal.patience.fx.CardView;

/**
 * Makes the launcher icons: a fan of four random cards, one of each suit. Arguments: the res directory of the android sources,
 * and optionally a seed. Run like SnapshotApp.
 */
public class IconApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private static final double DESIGN = 400;

    @Override
    public void start(Stage stage) throws Exception {
        List<String> args = getParameters().getRaw();
        Random random = args.size() > 1 ? new Random(Long.parseLong(args.get(1))) : new Random();
        String[] suits = { "S", "H", "D", "C" };
        double[] angles = { -33, -11, 11, 33 };
        Group fan = new Group();
        StringBuilder chosen = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            int face = 1 + random.nextInt(13);
            chosen.append(suits[i]).append(face).append(' ');
            ImageView card = new CardView(suits[i] + face, true);
            card.setFitWidth(150);
            card.setPreserveRatio(true);
            // the cards are turned around the bottom center of the card, which is the same point for all
            card.getTransforms().add(new Rotate(angles[i], 75, 215));
            fan.getChildren().add(card);
        }
        System.out.println("Cards: " + chosen);
        Rectangle background = new Rectangle(DESIGN, DESIGN, Color.web("#1f6b3a"));
        background.setArcWidth(DESIGN * 0.44);
        background.setArcHeight(DESIGN * 0.44);
        double k = 1.08;
        fan.getTransforms().add(0, new Scale(k, k));
        // place the pivot (75, 215 in the card) at the lower middle of the icon
        fan.setLayoutX(DESIGN / 2 - 75 * k);
        fan.setLayoutY(DESIGN * 0.88 - 215 * k);
        Pane icon = new Pane(background, fan);
        icon.setPrefSize(DESIGN, DESIGN);
        icon.setMinSize(DESIGN, DESIGN);
        icon.setMaxSize(DESIGN, DESIGN);
        Rectangle clip = new Rectangle(DESIGN, DESIGN);
        icon.setClip(clip);
        stage.setScene(new javafx.scene.Scene(icon, DESIGN, DESIGN, Color.TRANSPARENT));
        stage.show();
        Platform.runLater(() -> Platform.runLater(() -> {
            try {
                String[][] sizes = { { "mdpi", "48" }, { "hdpi", "72" }, { "xhdpi", "96" }, { "xxhdpi", "144" }, { "xxxhdpi", "192" }, { "store", "512" } };
                for (String[] size : sizes) {
                    int px = Integer.parseInt(size[1]);
                    SnapshotParameters params = new SnapshotParameters();
                    params.setFill(Color.TRANSPARENT);
                    params.setTransform(new Scale(px / DESIGN, px / DESIGN));
                    WritableImage image = icon.snapshot(params, new WritableImage(px, px));
                    File dir = size[0].equals("store") ? new File(args.get(0)) : new File(args.get(0), "mipmap-" + size[0]);
                    dir.mkdirs();
                    javax.imageio.ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png",
                        new File(dir, size[0].equals("store") ? "icon-512.png" : "ic_launcher.png"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            Platform.exit();
        }));
    }
}
