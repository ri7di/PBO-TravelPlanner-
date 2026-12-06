package travelplanner.ui;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import travelplanner.model.PlanStatus;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilitas antarmuka JavaFX bersama (Alert error/info/warning, format Rupiah,
 * dan styling komponen bertema Maroon & Blush Rose).
 */
public final class UiHelper {

    public static final String PRIMARY_MAROON   = "#7A1C2E";
    public static final String DARK_MAROON      = "#5C1120";
    public static final String SECONDARY_BLUSH  = "#FDF7F8";
    public static final String ACCENT_GOLD      = "#C9973E";

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private UiHelper() {}

    /** Menampilkan dialog error berbasis Alert (Exception Handling di UI) */
    public static void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    /** Menampilkan dialog peringatan berbasis Alert */
    public static void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message);
    }

    /** Menampilkan dialog informasi berbasis Alert */
    public static void showInfo(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /** Format angka ke mata uang Rupiah, mis. Rp 1.500.000 */
    public static String formatRupiah(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(ID_LOCALE);
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(Math.round(amount));
    }

    /** Membuat label judul bagian bertema maroon */
    public static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        label.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_MAROON + ";");
        return label;
    }

    /** Membuat label keterangan sekunder yang lembut */
    public static Label mutedLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("muted-label");
        label.setStyle("-fx-text-fill: #6E4E55; -fx-font-size: 12px;");
        return label;
    }

    /** Membungkus konten menjadi kartu putih berbingkai halus */
    public static VBox createCard(double spacing, Node... children) {
        VBox card = new VBox(spacing, children);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; "
                + "-fx-border-color: #E8D5DA; -fx-border-radius: 10;");
        return card;
    }

    /** Mengaktifkan pertumbuhan vertikal pada node di dalam VBox */
    public static void growVertically(Node node) {
        VBox.setVgrow(node, Priority.ALWAYS);
    }

    /** Terapkan gaya tombol primary maroon */
    public static void stylePrimaryButton(Button btn) {
        btn.getStyleClass().add("primary-button");
        btn.setStyle("-fx-background-color: " + PRIMARY_MAROON
                + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7;");
    }

    /** Terapkan gaya tombol sekunder (blush + teks maroon) */
    public static void styleSecondaryButton(Button btn) {
        btn.getStyleClass().add("secondary-button");
        btn.setStyle("-fx-background-color: #F7E8EB; -fx-text-fill: " + PRIMARY_MAROON
                + "; -fx-border-color: #D8B4BD; -fx-border-radius: 7; -fx-background-radius: 7; -fx-font-weight: bold;");
    }

    /** Terapkan gaya tombol aksen warm amber/gold */
    public static void styleAccentButton(Button btn) {
        btn.getStyleClass().add("accent-button");
        btn.setStyle("-fx-background-color: #B45309; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7;");
    }

    /** Terapkan gaya tombol sukses emerald */
    public static void styleSuccessButton(Button btn) {
        btn.getStyleClass().add("success-button");
        btn.setStyle("-fx-background-color: #1E6F50; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7;");
    }

    /** Terapkan gaya tombol hapus crimson */
    public static void styleDangerButton(Button btn) {
        btn.getStyleClass().add("danger-button");
        btn.setStyle("-fx-background-color: #B91C1C; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 7;");
    }

    /** Memperbarui badge pill status rencana dengan warna semantik */
    public static void applyStatusBadge(Label badge, PlanStatus status) {
        if (status == null) {
            badge.setText("-");
            return;
        }
        badge.setText(status.name());
        String base = "-fx-padding: 4 12 4 12; -fx-background-radius: 20; -fx-font-weight: bold; -fx-font-size: 11px; ";
        switch (status) {
            case DIKONFIRMASI -> badge.setStyle(base + "-fx-background-color: #DCFCE7; -fx-text-fill: #166534;");
            case PERLU_TINJAU -> badge.setStyle(base + "-fx-background-color: #FEF3C7; -fx-text-fill: #92400E;");
            default           -> badge.setStyle(base + "-fx-background-color: #F7E8EB; -fx-text-fill: " + PRIMARY_MAROON + ";");
        }
    }
}
