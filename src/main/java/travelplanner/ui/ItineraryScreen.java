package travelplanner.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import travelplanner.model.Activity;
import travelplanner.model.ItineraryDay;
import travelplanner.model.TripPlan;

import java.util.List;

/**
 * Tab 2: Penyusunan itinerari harian (maks. 3 aktivitas per hari, BR-06).
 * Menggunakan ComboBox hari, ListView saran aktivitas dan aktivitas hari ini,
 * serta Alert jika input belum lengkap atau kapasitas harian penuh.
 */
public class ItineraryScreen {

    private final PlannerContext context;

    private Label planInfoLabel;
    private ComboBox<ItineraryDay> dayCombo;
    private CheckBox showAllCheck;
    private ListView<Activity> availableListView;
    private ListView<Activity> scheduledListView;

    public ItineraryScreen(PlannerContext context) {
        this.context = context;
        context.addRefreshListener(this::refreshView);
    }

    /** Membangun layout Tab "Itinerari" secara manual (tanpa FXML) */
    public Node buildView() {
        planInfoLabel = new Label();
        planInfoLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: " + UiHelper.PRIMARY_MAROON + ";");

        dayCombo = new ComboBox<>();
        dayCombo.setPrefWidth(220);
        dayCombo.setConverter(new StringConverter<>() {
            @Override public String toString(ItineraryDay d) {
                return (d == null) ? "" : "Hari ke-" + d.getDayNumber()
                        + " (" + d.getActivities().size() + "/" + ItineraryDay.MAX_ACTIVITIES + " aktivitas)";
            }
            @Override public ItineraryDay fromString(String s) { return null; }
        });
        dayCombo.setOnAction(e -> refreshScheduledList());

        showAllCheck = new CheckBox("Tampilkan semua aktivitas destinasi");
        showAllCheck.setOnAction(e -> refreshAvailableList());

        HBox topControls = new HBox(16, new Label("Pilih Hari:"), dayCombo, showAllCheck);
        topControls.setAlignment(Pos.CENTER_LEFT);

        VBox headerCard = UiHelper.createCard(8, planInfoLabel, topControls);

        // Kiri: saran aktivitas sesuai preferensi
        availableListView = new ListView<>();
        availableListView.setCellFactory(lv -> createActivityCell());
        UiHelper.growVertically(availableListView);

        Button addBtn = new Button("Tambah ke Hari Ini →");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        UiHelper.styleSuccessButton(addBtn);
        addBtn.setOnAction(e -> handleAddActivity());

        VBox leftCard = UiHelper.createCard(
                10,
                UiHelper.sectionTitle("Saran Aktivitas"),
                UiHelper.mutedLabel("Disaring berdasarkan preferensi traveler & kapasitas harian (BR-06)."),
                availableListView,
                addBtn
        );
        HBox.setHgrow(leftCard, Priority.ALWAYS);

        // Kanan: aktivitas terjadwal pada hari terpilih
        scheduledListView = new ListView<>();
        scheduledListView.setCellFactory(lv -> createActivityCell());
        UiHelper.growVertically(scheduledListView);

        Button removeBtn = new Button("Hapus dari Hari Ini");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        UiHelper.styleDangerButton(removeBtn);
        removeBtn.setOnAction(e -> handleRemoveActivity());

        VBox rightCard = UiHelper.createCard(
                10,
                UiHelper.sectionTitle("Aktivitas Terjadwal"),
                UiHelper.mutedLabel("Maksimal " + ItineraryDay.MAX_ACTIVITIES + " aktivitas per hari."),
                scheduledListView,
                removeBtn
        );
        HBox.setHgrow(rightCard, Priority.ALWAYS);

        HBox listsBox = new HBox(16, leftCard, rightCard);
        VBox.setVgrow(listsBox, Priority.ALWAYS);

        VBox root = new VBox(14, headerCard, listsBox);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: " + UiHelper.SECONDARY_BLUSH + ";");

        refreshView();
        return root;
    }

    private ListCell<Activity> createActivityCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Activity item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + "  [" + item.getCategory() + "]\n"
                            + UiHelper.formatRupiah(item.getPrice()) + "/orang  •  Durasi "
                            + item.getDurationHours() + " jam");
                }
            }
        };
    }

    private void handleAddActivity() {
        try {
            TripPlan plan = context.getActivePlan();
            if (plan == null) {
                UiHelper.showWarning("Belum Ada Rencana", "Buat atau pilih rencana perjalanan terlebih dahulu.");
                return;
            }
            ItineraryDay day = dayCombo.getValue();
            if (day == null) {
                UiHelper.showWarning("Pilih Hari", "Pilih hari itinerari terlebih dahulu.");
                return;
            }
            Activity selected = availableListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiHelper.showWarning("Pilih Aktivitas", "Pilih aktivitas yang ingin ditambahkan.");
                return;
            }
            if (day.getActivities().size() >= ItineraryDay.MAX_ACTIVITIES) {
                UiHelper.showError("Batas Aktivitas Tercapai",
                        "Setiap hari maksimal berisi " + ItineraryDay.MAX_ACTIVITIES + " aktivitas (BR-06).");
                return;
            }
            if (day.getActivities().contains(selected)) {
                UiHelper.showWarning("Sudah Terdaftar", "Aktivitas ini sudah ada pada Hari ke-" + day.getDayNumber() + ".");
                return;
            }

            day.addActivity(selected);
            context.saveAllPlans();
            context.notifyRefresh();
        } catch (Exception ex) {
            UiHelper.showError("Gagal Menambah Aktivitas", ex.getMessage());
        }
    }

    private void handleRemoveActivity() {
        try {
            TripPlan plan = context.getActivePlan();
            ItineraryDay day = dayCombo.getValue();
            Activity selected = scheduledListView.getSelectionModel().getSelectedItem();
            if (plan == null || day == null || selected == null) {
                UiHelper.showWarning("Pilih Aktivitas", "Pilih aktivitas terjadwal yang akan dihapus.");
                return;
            }

            day.removeActivity(selected);
            context.saveAllPlans();
            context.notifyRefresh();
        } catch (Exception ex) {
            UiHelper.showError("Gagal Menghapus Aktivitas", ex.getMessage());
        }
    }

    private void refreshView() {
        if (planInfoLabel == null) return;
        TripPlan plan = context.getActivePlan();
        if (plan == null) {
            planInfoLabel.setText("Belum ada rencana aktif.");
            dayCombo.setItems(FXCollections.observableArrayList());
            availableListView.setItems(FXCollections.observableArrayList());
            scheduledListView.setItems(FXCollections.observableArrayList());
            return;
        }

        if (plan.getDays().isEmpty()) {
            for (int i = 1; i <= Math.max(1, plan.getNights()); i++) {
                plan.addDay(new ItineraryDay(i));
            }
        }

        planInfoLabel.setText("Itinerari Rencana " + plan.getId()
                + "  •  " + plan.getDestination().getName()
                + " (" + plan.getNights() + " malam)");

        ItineraryDay prevDay = dayCombo.getValue();
        dayCombo.setItems(FXCollections.observableArrayList(plan.getDays()));
        if (prevDay != null && plan.getDays().contains(prevDay)) {
            dayCombo.setValue(prevDay);
        } else if (!plan.getDays().isEmpty()) {
            dayCombo.getSelectionModel().selectFirst();
        }

        refreshAvailableList();
        refreshScheduledList();
    }

    private void refreshAvailableList() {
        TripPlan plan = context.getActivePlan();
        if (plan == null || plan.getDestination() == null) {
            availableListView.setItems(FXCollections.observableArrayList());
            return;
        }
        try {
            List<Activity> items = showAllCheck.isSelected()
                    ? plan.getDestination().getActivities()
                    : context.getPlanner().suggestActivities(plan);
            availableListView.setItems(FXCollections.observableArrayList(items));
        } catch (Exception ex) {
            UiHelper.showError("Gagal Memuat Aktivitas", ex.getMessage());
        }
    }

    private void refreshScheduledList() {
        ItineraryDay day = dayCombo.getValue();
        if (day == null) {
            scheduledListView.setItems(FXCollections.observableArrayList());
            return;
        }
        scheduledListView.setItems(FXCollections.observableArrayList(day.getActivities()));
    }
}
