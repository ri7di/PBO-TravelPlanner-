package travelplanner.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class SplashScreen {

    private static final double SCENE_WIDTH = 980;
    private static final double SCENE_HEIGHT = 660;

    private final List<Animation> runningAnimations = new ArrayList<>();
    private boolean finished = false;

    // Membangun Scene splash screen dan memicu onFinish saat selesai atau tombol
    // diklik
    public Scene buildScene(Runnable onFinish) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #4A0C18, "
                + UiHelper.PRIMARY_MAROON + ", #8E2438);");

        // Identitas
        Label badgeLabel = new Label("UAS PEMROGRAMAN BERORIENTASI OBJEK 2026  •  TEMA D20");
        badgeLabel.setStyle("-fx-background-color: rgba(201, 151, 62, 0.22); "
                + "-fx-text-fill: #FDE68A; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-padding: 5 14 5 14; -fx-background-radius: 20; "
                + "-fx-border-color: #C9973E; -fx-border-radius: 20;");

        Label titleLabel = new Label("Smart Travel Planner & Budget Management");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Label subtitleLabel = new Label("Perencanaan Perjalanan Cerdas, Itinerari Harian, dan Alternatif Anggaran");
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #F7D9DF;");

        // Kartu 3 Identitas Anggota Kelompok + NPM
        HBox teamBox = new HBox(14,
                createMemberCard("Anggota 1", "Mohammad Ersa Faturohman", "257006111128"),
                createMemberCard("Anggota 2", "Muhammad Rizki Fadlillah", "257006111157"),
                createMemberCard("Anggota 3", "Rendi Maulana", "257006111172"));
        teamBox.setAlignment(Pos.CENTER);

        VBox topContent = new VBox(10, badgeLabel, titleLabel, subtitleLabel, teamBox);
        topContent.setAlignment(Pos.CENTER);
        topContent.setPadding(new Insets(26, 24, 14, 24));

        // ===== Bagian Tengah: Kanvas Animasi Pesawat, Kereta, dan Bus =====
        Pane animationPane = createTransportAnimationPane();
        StackPane stageContainer = new StackPane(animationPane);
        stageContainer.setPadding(new Insets(0, 28, 0, 28));

        // ===== Bagian Bawah: Progress Bar & Tombol Masuk =====
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(420);
        progressBar.setPrefHeight(10);
        progressBar.setStyle("-fx-accent: " + UiHelper.ACCENT_GOLD + ";");

        Label statusLabel = new Label("Menyiapkan aplikasi perencanaan perjalanan...");
        statusLabel.setStyle("-fx-text-fill: #F7D9DF; -fx-font-size: 12px;");

        Button enterBtn = new Button("Masuk ke Aplikasi →");
        enterBtn.setStyle("-fx-background-color: " + UiHelper.ACCENT_GOLD + "; "
                + "-fx-text-fill: #2D141A; -fx-font-weight: bold; "
                + "-fx-padding: 9 22 9 22; -fx-background-radius: 20; -fx-cursor: hand;");

        VBox bottomBox = new VBox(8, progressBar, statusLabel, enterBtn);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(14, 24, 24, 24));

        root.setTop(topContent);
        root.setCenter(stageContainer);
        root.setBottom(bottomBox);

        // Animasi loading progress ~4.2 detik, lalu fade-out ke aplikasi utama
        Timeline loadingTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(progressBar.progressProperty(), 0.0)),
                new KeyFrame(Duration.seconds(1.4),
                        e -> statusLabel.setText("Memuat katalog destinasi & transportasi..."),
                        new KeyValue(progressBar.progressProperty(), 0.4)),
                new KeyFrame(Duration.seconds(2.8),
                        e -> statusLabel.setText("Menyiapkan kalkulator anggaran & alternatif..."),
                        new KeyValue(progressBar.progressProperty(), 0.8)),
                new KeyFrame(Duration.seconds(4.0),
                        e -> statusLabel.setText("Siap digunakan!"),
                        new KeyValue(progressBar.progressProperty(), 1.0)));
        loadingTimeline.setOnFinished(e -> triggerFinish(root, onFinish));
        loadingTimeline.play();
        runningAnimations.add(loadingTimeline);

        enterBtn.setOnAction(e -> triggerFinish(root, onFinish));

        return new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
    }

    private void triggerFinish(Pane root, Runnable onFinish) {
        if (finished) {
            return;
        }
        finished = true;
        FadeTransition fadeOut = new FadeTransition(Duration.millis(350), root);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.15);
        fadeOut.setOnFinished(ev -> {
            stopAllAnimations();
            if (onFinish != null) {
                onFinish.run();
            }
        });
        fadeOut.play();
    }

    private void stopAllAnimations() {
        for (Animation anim : runningAnimations) {
            anim.stop();
        }
        runningAnimations.clear();
    }

    private VBox createMemberCard(String role, String name, String nim) {
        Label roleLabel = new Label(role.toUpperCase());
        roleLabel.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #FDE68A;");

        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Label nimLabel = new Label("NIM: " + nim);
        nimLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #F7D9DF;");

        VBox card = new VBox(3, roleLabel, nameLabel, nimLabel);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(220);
        card.setPadding(new Insets(10, 14, 10, 14));
        card.setStyle("-fx-background-color: rgba(255, 255, 255, 0.12); "
                + "-fx-background-radius: 10; "
                + "-fx-border-color: rgba(255, 255, 255, 0.25); "
                + "-fx-border-radius: 10;");
        return card;
    }

    /**
     * Membuat kanvas animasi berisi jalur udara (Pesawat), jalur rel (Kereta), dan
     * jalan raya (Bus)
     */
    private Pane createTransportAnimationPane() {
        double paneWidth = 924;
        double paneHeight = 250;

        Pane canvas = new Pane();
        canvas.setPrefSize(paneWidth, paneHeight);
        canvas.setMaxSize(paneWidth, paneHeight);
        canvas.setStyle("-fx-background-color: rgba(253, 247, 248, 0.96); "
                + "-fx-background-radius: 14; "
                + "-fx-border-color: " + UiHelper.ACCENT_GOLD + "; "
                + "-fx-border-width: 1.5; -fx-border-radius: 14;");

        // Clip agar kendaraan keluar-masuk mulus di tepi kartu
        Rectangle clip = new Rectangle(paneWidth, paneHeight);
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        canvas.setClip(clip);

        // Dekorasi awan lembut di jalur pesawat
        Group clouds = new Group(
                createCloud(130, 34),
                createCloud(460, 26),
                createCloud(760, 42));

        // Jalur 1 (atas): Pesawat terbang kiri -> kanan + mengayun lembut
        Group plane = createPlaneShape();
        plane.setLayoutY(36);
        TranslateTransition planeMove = new TranslateTransition(Duration.seconds(5.5), plane);
        planeMove.setFromX(-140);
        planeMove.setToX(paneWidth + 80);
        planeMove.setCycleCount(Animation.INDEFINITE);

        TranslateTransition planeBob = new TranslateTransition(Duration.seconds(1.1), plane);
        planeBob.setFromY(-4);
        planeBob.setToY(5);
        planeBob.setAutoReverse(true);
        planeBob.setCycleCount(Animation.INDEFINITE);

        ParallelTransition planeAnim = new ParallelTransition(planeMove, planeBob);
        planeAnim.play();
        runningAnimations.add(planeAnim);

        // Jalur 2 (tengah): Rel + Kereta Api kiri -> kanan
        Line railTop = new Line(0, 146, paneWidth, 146);
        railTop.setStroke(Color.web("#7A1C2E"));
        railTop.setStrokeWidth(2.5);
        Line railBottom = new Line(0, 151, paneWidth, 151);
        railBottom.setStroke(Color.web("#A87983"));
        railBottom.setStrokeWidth(1.5);

        Group sleepers = new Group();
        for (int x = 10; x < paneWidth; x += 24) {
            Line sleeper = new Line(x, 145, x + 8, 153);
            sleeper.setStroke(Color.web("#7A1C2E", 0.45));
            sleeper.setStrokeWidth(2);
            sleepers.getChildren().add(sleeper);
        }

        Group train = createTrainShape();
        train.setLayoutY(104);
        TranslateTransition trainAnim = new TranslateTransition(Duration.seconds(7.0), train);
        trainAnim.setFromX(-250);
        trainAnim.setToX(paneWidth + 60);
        trainAnim.setCycleCount(Animation.INDEFINITE);
        trainAnim.play();
        runningAnimations.add(trainAnim);

        // Jalur 3 (bawah): Jalan raya + Bus wisata kanan -> kiri
        Rectangle road = new Rectangle(0, 198, paneWidth, 52);
        road.setFill(Color.web("#3B1C24"));

        Group roadDashes = new Group();
        for (int x = 15; x < paneWidth; x += 50) {
            Rectangle dash = new Rectangle(x, 223, 26, 3);
            dash.setFill(Color.web("#FDE68A", 0.75));
            roadDashes.getChildren().add(dash);
        }

        Group bus = createBusShape();
        bus.setLayoutY(170);
        TranslateTransition busAnim = new TranslateTransition(Duration.seconds(6.2), bus);
        busAnim.setFromX(paneWidth + 80);
        busAnim.setToX(-170);
        busAnim.setCycleCount(Animation.INDEFINITE);
        busAnim.play();
        runningAnimations.add(busAnim);

        canvas.getChildren().addAll(
                clouds, plane,
                sleepers, railTop, railBottom, train,
                road, roadDashes, bus);
        return canvas;
    }

    private Group createCloud(double x, double y) {
        Circle c1 = new Circle(x, y + 6, 12, Color.web("#F2DADF", 0.7));
        Circle c2 = new Circle(x + 14, y, 16, Color.web("#F2DADF", 0.7));
        Circle c3 = new Circle(x + 28, y + 6, 12, Color.web("#F2DADF", 0.7));
        return new Group(c1, c2, c3);
    }

    /** Vektor Pesawat (menghadap kanan) */
    private Group createPlaneShape() {
        Polygon fuselage = new Polygon(
                0, 18,
                82, 14,
                104, 22,
                84, 30,
                0, 26);
        fuselage.setFill(Color.web(UiHelper.PRIMARY_MAROON));

        Polygon tail = new Polygon(
                2, 18,
                14, 0,
                26, 0,
                20, 18);
        tail.setFill(Color.web(UiHelper.ACCENT_GOLD));

        Polygon wing = new Polygon(
                36, 22,
                60, 22,
                44, 42,
                30, 42);
        wing.setFill(Color.web(UiHelper.DARK_MAROON));

        Rectangle cockpit = new Rectangle(80, 18, 12, 5);
        cockpit.setArcWidth(4);
        cockpit.setArcHeight(4);
        cockpit.setFill(Color.web("#FDE68A"));

        Group g = new Group(wing, fuselage, tail, cockpit);
        for (int i = 0; i < 4; i++) {
            Circle win = new Circle(30 + i * 12, 22, 2.2, Color.WHITE);
            g.getChildren().add(win);
        }
        return g;
    }

    /** Vektor Kereta Api (lokomotif + 2 gerbong, menghadap kanan) */
    private Group createTrainShape() {
        Group g = new Group();

        // Gerbong belakang & tengah
        for (int c = 0; c < 2; c++) {
            double ox = c * 74;
            Rectangle car = new Rectangle(ox, 8, 68, 30);
            car.setArcWidth(6);
            car.setArcHeight(6);
            car.setFill(Color.web(UiHelper.PRIMARY_MAROON));

            Rectangle stripe = new Rectangle(ox, 26, 68, 5);
            stripe.setFill(Color.web(UiHelper.ACCENT_GOLD));

            g.getChildren().addAll(car, stripe);
            for (int w = 0; w < 3; w++) {
                Rectangle win = new Rectangle(ox + 8 + w * 19, 13, 13, 9);
                win.setArcWidth(3);
                win.setArcHeight(3);
                win.setFill(Color.web("#FDF7F8"));
                g.getChildren().add(win);
            }
            g.getChildren().addAll(
                    new Circle(ox + 15, 40, 5, Color.web("#2D141A")),
                    new Circle(ox + 53, 40, 5, Color.web("#2D141A")));
        }

        // Lokomotif depan
        double lx = 148;
        Polygon loco = new Polygon(
                lx, 6,
                lx + 62, 6,
                lx + 76, 22,
                lx + 76, 38,
                lx, 38);
        loco.setFill(Color.web(UiHelper.DARK_MAROON));

        Rectangle locoStripe = new Rectangle(lx, 26, 76, 5);
        locoStripe.setFill(Color.web(UiHelper.ACCENT_GOLD));

        Polygon windshield = new Polygon(
                lx + 46, 10,
                lx + 60, 10,
                lx + 69, 21,
                lx + 46, 21);
        windshield.setFill(Color.web("#FDE68A"));

        Circle wheel1 = new Circle(lx + 18, 40, 5.5, Color.web("#2D141A"));
        Circle wheel2 = new Circle(lx + 54, 40, 5.5, Color.web("#2D141A"));

        g.getChildren().addAll(loco, locoStripe, windshield, wheel1, wheel2);
        return g;
    }

    /** Vektor Bus Wisata (menghadap kiri) */
    private Group createBusShape() {
        Rectangle body = new Rectangle(0, 4, 128, 38);
        body.setArcWidth(14);
        body.setArcHeight(14);
        body.setFill(Color.web(UiHelper.ACCENT_GOLD));
        body.setStroke(Color.web(UiHelper.DARK_MAROON));
        body.setStrokeWidth(1.5);

        Rectangle maroonBand = new Rectangle(0, 26, 128, 8);
        maroonBand.setFill(Color.web(UiHelper.PRIMARY_MAROON));

        Rectangle frontGlass = new Rectangle(6, 9, 20, 14);
        frontGlass.setArcWidth(5);
        frontGlass.setArcHeight(5);

        Circle headlight = new Circle(3, 33, 3.2, Color.web("#FEF08A"));

        Circle wheelFront = new Circle(28, 44, 7.5, Color.web("#1F1215"));
        Circle hubFront = new Circle(28, 44, 3.2, Color.web("#E8D5DA"));
        Circle wheelBack = new Circle(98, 44, 7.5, Color.web("#1F1215"));
        Circle hubBack = new Circle(98, 44, 3.2, Color.web("#E8D5DA"));

        Group g = new Group(body, maroonBand, frontGlass, headlight,
                wheelFront, hubFront, wheelBack, hubBack);

        for (int i = 0; i < 4; i++) {
            Rectangle win = new Rectangle(32 + i * 22, 9, 17, 13);
            win.setArcWidth(3);
            win.setArcHeight(3);
            win.setFill(Color.web("#FFFFFF"));
            g.getChildren().add(win);
        }
        return g;
    }
}
