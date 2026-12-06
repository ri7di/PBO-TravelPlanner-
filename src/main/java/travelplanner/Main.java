package travelplanner;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import travelplanner.model.TripPlan;
import travelplanner.repository.JsonPlanRepository;
import travelplanner.repository.PlanRepository;
import travelplanner.service.TravelPlanner;
import travelplanner.ui.*;

import java.net.URL;

/**
 * Entry point aplikasi Smart Travel Planner & Budget Management.
 * Menerapkan konsep PBO:
 *  - Inheritance        : extends javafx.application.Application
 *  - Exception Handling : menangkap kegagalan muat data/aksi UI dan menampilkannya lewat Alert.
 *
 * Jalankan dengan: mvn javafx:run
 */
public class Main extends Application {

    private static final String THEME_CSS_PATH = "/travelplanner/ui/theme.css";

    private Label activeBannerLabel;
    private Label headerStatusBadge;

    @Override
    public void start(Stage primaryStage) {
        try {
            primaryStage.setTitle("Smart Travel Planner & Budget Management");
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(620);

            // Tampilkan Splash Page dengan animasi transportasi & identitas kelompok terlebih dahulu
            SplashScreen splash = new SplashScreen();
            Scene splashScene = splash.buildScene(() -> showMainApp(primaryStage));
            primaryStage.setScene(splashScene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (Exception ex) {
            UiHelper.showError("Gagal Memulai Aplikasi",
                    "Terjadi kesalahan saat memuat aplikasi:\n" + ex.getMessage());
        }
    }

    /** Membangun dan menampilkan antarmuka utama 4 tab setelah Splash Screen selesai */
    private void showMainApp(Stage primaryStage) {
        try {
            PlanRepository repository = new JsonPlanRepository();
            PlanRepository.CatalogData catalogData = repository.loadCatalog();
            TravelPlanner planner = new TravelPlanner();
            PlannerContext context = new PlannerContext(planner, repository, catalogData);

            // Header bar bertema Maroon sebagai primary color dengan aksen Gold/Blush
            Label appTitle = new Label("Smart Travel Planner");
            appTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

            Label appSubtitle = new Label("Perencanaan Perjalanan & Manajemen Anggaran (D20)");
            appSubtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #F7D9DF;");

            VBox titleBox = new VBox(2, appTitle, appSubtitle);

            activeBannerLabel = new Label();
            activeBannerLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

            headerStatusBadge = new Label("DRAFT");

            HBox activeInfoBox = new HBox(10, activeBannerLabel, headerStatusBadge);
            activeInfoBox.setAlignment(Pos.CENTER_RIGHT);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox header = new HBox(14, titleBox, spacer, activeInfoBox);
            header.getStyleClass().add("app-header");
            header.setAlignment(Pos.CENTER_LEFT);
            header.setPadding(new Insets(14, 20, 14, 20));
            header.setStyle("-fx-background-color: linear-gradient(to right, "
                    + UiHelper.DARK_MAROON + ", " + UiHelper.PRIMARY_MAROON + "); "
                    + "-fx-border-color: " + UiHelper.ACCENT_GOLD + "; -fx-border-width: 0 0 2 0;");

            context.addRefreshListener(() -> updateBanner(context.getActivePlan()));
            updateBanner(context.getActivePlan());

            // TabPane berisi 4 tab utama sesuai spesifikasi (tanpa FXML)
            TabPane tabPane = new TabPane();
            tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

            CreatePlanScreen createPlanScreen = new CreatePlanScreen(context);
            ItineraryScreen itineraryScreen = new ItineraryScreen(context);
            CostSummaryScreen costSummaryScreen = new CostSummaryScreen(context);
            AlternativesScreen alternativesScreen = new AlternativesScreen(context);

            tabPane.getTabs().addAll(
                    new Tab("Buat Rencana", createPlanScreen.buildView()),
                    new Tab("Itinerari", itineraryScreen.buildView()),
                    new Tab("Ringkasan Biaya", costSummaryScreen.buildView()),
                    new Tab("Perubahan dan Alternatif", alternativesScreen.buildView())
            );

            BorderPane root = new BorderPane();
            root.setTop(header);
            root.setCenter(tabPane);

            Scene scene = new Scene(root, 1060, 720);
            URL cssUrl = getClass().getResource(THEME_CSS_PATH);
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
        } catch (Exception ex) {
            UiHelper.showError("Gagal Memuat Halaman Utama",
                    "Terjadi kesalahan saat memuat data aplikasi:\n" + ex.getMessage());
        }
    }

    private void updateBanner(TripPlan plan) {
        if (activeBannerLabel == null) return;
        if (plan == null) {
            activeBannerLabel.setText("Belum ada rencana aktif");
            UiHelper.applyStatusBadge(headerStatusBadge, null);
        } else {
            String dest = (plan.getDestination() != null) ? plan.getDestination().getCity() : "-";
            activeBannerLabel.setText("Aktif: " + plan.getId() + " (" + dest + ")");
            UiHelper.applyStatusBadge(headerStatusBadge, plan.getStatus());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
