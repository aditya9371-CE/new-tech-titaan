package com.example.View;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;

public class SplashScreen extends Application {

    // >>> ADD YOUR BACKGROUND IMAGE HERE, e.g. "/assete/backgroundimage.jpeg" <<<
    private static final String BACKGROUND = "";

    private static final String LOGO = "/assete/logo.jpeg";
    private static final String AUDIO = "/assete/intro.mp3";
    private static final double SECONDS = 12;

    private MediaPlayer player;
    private PauseTransition timer;
    private boolean finished;

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #113d2d, #19523c);");
        root.setCursor(Cursor.HAND);

        // Background picture, with a dark layer so the text stays readable
        Image bg = loadImage(BACKGROUND);
        if (bg != null) {
            ImageView bgView = new ImageView(bg);
            bgView.setManaged(false);
            bgView.setPreserveRatio(true);
            // scale to cover the whole window without stretching
            Runnable cover = () -> {
                double scale = Math.max(root.getWidth() / bg.getWidth(), root.getHeight() / bg.getHeight());
                bgView.setFitWidth(bg.getWidth() * scale);
                bgView.setFitHeight(bg.getHeight() * scale);
                bgView.relocate((root.getWidth() - bg.getWidth() * scale) / 2,
                        (root.getHeight() - bg.getHeight() * scale) / 2);
            };
            root.widthProperty().addListener((o, a, b) -> cover.run());
            root.heightProperty().addListener((o, a, b) -> cover.run());

            Region shade = new Region();
            shade.setStyle("-fx-background-color: rgba(0, 0, 0, 0.45);");
            root.getChildren().addAll(bgView, shade);
        }

        VBox page = new VBox(20);
        page.setAlignment(Pos.CENTER);

        Image logo = loadImage(LOGO);
        if (logo != null) {
            Circle circle = new Circle(160);
            circle.setFill(new ImagePattern(logo));
            page.getChildren().add(circle);

            ScaleTransition zoom = new ScaleTransition(Duration.seconds(1.2), circle);
            zoom.setFromX(0.2);
            zoom.setFromY(0.2);
            zoom.setToX(1);
            zoom.setToY(1);

            ScaleTransition pulse = new ScaleTransition(Duration.seconds(1), circle);
            pulse.setToX(1.06);
            pulse.setToY(1.06);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(10);

            new SequentialTransition(zoom, pulse).play();
        }

        Label title = new Label("My Dairy Farm");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 36px; -fx-font-weight: bold;");
        Label hint = new Label("Click anywhere to continue");
        hint.setStyle("-fx-text-fill: #e3cb98; -fx-font-size: 15px;");
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(320);
        bar.setStyle("-fx-accent: #e3cb98;");
        page.getChildren().addAll(title, hint, bar);
        root.getChildren().add(page);

        TranslateTransition slide = new TranslateTransition(Duration.seconds(1.5), title);
        slide.setFromY(60);
        slide.setToY(0);

        FadeTransition blink = new FadeTransition(Duration.seconds(0.8), hint);
        blink.setFromValue(1);
        blink.setToValue(0.25);
        blink.setAutoReverse(true);
        blink.setCycleCount(15);

        Timeline loading = new Timeline(new KeyFrame(Duration.seconds(SECONDS),
                new KeyValue(bar.progressProperty(), 1)));

        timer = new PauseTransition(Duration.seconds(SECONDS));
        timer.setOnFinished(e -> openNextPage(stage));
        root.setOnMouseClicked(e -> openNextPage(stage));

        stage.setTitle("My Dairy Farm");
        stage.setScene(new Scene(root, 1280, 800));
        stage.setMaximized(true);
        stage.show();

        playAudio();
        slide.play();
        blink.play();
        loading.play();
        timer.play();
    }

    private Image loadImage(String path) {
        if (path.isBlank()) return null;
        URL url = getClass().getResource(path);
        if (url == null) {
            System.out.println("Splash image not found: " + path);
            return null;
        }
        Image image = new Image(url.toExternalForm());
        if (image.isError()) {
            System.out.println("Splash image could not be read: " + path);
            return null;
        }
        return image;
    }

    private void playAudio() {
        URL audio = getClass().getResource(AUDIO);
        if (audio == null) {
            System.out.println("Splash audio not found: " + AUDIO);
            return;
        }
        try {
            player = new MediaPlayer(new Media(audio.toExternalForm()));
            player.play();
        } catch (Exception ex) {
            System.out.println("Splash audio could not play: " + ex.getMessage());
        }
    }

    private void openNextPage(Stage stage) {
        if (finished) return; // click and timer must not both open it
        finished = true;

        timer.stop();
        if (player != null) player.stop();

        try {
            new HomePage().start(stage);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}