package travelplanner.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import travelplanner.exception.InvalidPlanException;
import travelplanner.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tab 1: Form pembuatan rencana perjalanan baru dan pemilihan rencana tersimpan.
 * Menggunakan ComboBox, ListView, CheckBox, dan Alert untuk menangani InvalidPlanException.
 */
public class CreatePlanScreen {

    private final PlannerContext context;

    private TextField travelerField;
    private ComboBox<Destination> destinationCombo;
    private ComboBox<Transportation> transportCombo;
    private ComboBox<Accommodation> accomCombo;
    private TextField peopleField;
    private TextField nightsField;
    private TextField budgetField;
    private CheckBox roundTripCheck;
    private List<CheckBox> prefChecks;
    private ListView<TripPlan> plansListView;

    public CreatePlanScreen(PlannerContext context) {
        this.context = context;
        context.addRefreshListener(this::refreshPlansList);
    }

    /** Membangun layout Tab "Buat Rencana" secara manual (tanpa FXML) */
    public Node buildView() {
        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(11);

        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setMinWidth(135);
        ColumnConstraints inputCol = new ColumnConstraints();
        inputCol.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelCol, inputCol);

        Traveler defaultTraveler = context.getDefaultTraveler();
        travelerField = new TextField(defaultTraveler.getName());
        travelerField.setPromptText("Masukkan nama traveler");

        destinationCombo = new ComboBox<>(
                FXCollections.observableArrayList(context.getCatalogData().getDestinations()));
        destinationCombo.setMaxWidth(Double.MAX_VALUE);
        destinationCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Destination d) {
                return (d == null) ? "" : d.getName() + " (" + d.getCity() + ")";
            }
            @Override public Destination fromString(String s) { return null; }
        });

        transportCombo = new ComboBox<>();
        transportCombo.setMaxWidth(Double.MAX_VALUE);
        transportCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Transportation t) {
                return (t == null) ? "" : t.getDescription() + " — " + UiHelper.formatRupiah(t.getBasePrice()) + "/org";
            }
            @Override public Transportation fromString(String s) { return null; }
        });

        accomCombo = new ComboBox<>();
        accomCombo.setMaxWidth(Double.MAX_VALUE);
        accomCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Accommodation a) {
                return (a == null) ? "" : a.getDescription() + " — " + UiHelper.formatRupiah(a.getPricePerNight()) + "/mlm";
            }
            @Override public Accommodation fromString(String s) { return null; }
        });

        destinationCombo.setOnAction(e -> updateTransportAndAccomOptions());
        if (!destinationCombo.getItems().isEmpty()) {
            destinationCombo.getSelectionModel().selectFirst();
            updateTransportAndAccomOptions();
        }

        peopleField = new TextField("2");
        nightsField = new TextField("2");
        budgetField = new TextField("8000000");
        roundTripCheck = new CheckBox("Pulang-pergi (biaya transportasi × 2)");
        roundTripCheck.setSelected(true);

        String[] categories = {"ALAM", "BUDAYA", "KULINER", "BELANJA", "PETUALANGAN"};
        prefChecks = new ArrayList<>();
        FlowPane prefPane = new FlowPane(12, 8);
        for (String cat : categories) {
            CheckBox cb = new CheckBox(cat);
            if (defaultTraveler.getPreferences().contains(cat)) {
                cb.setSelected(true);
            }
            prefChecks.add(cb);
            prefPane.getChildren().add(cb);
        }

        int row = 0;
        form.add(new Label("Nama Traveler"), 0, row);
        form.add(travelerField, 1, row++);

        form.add(new Label("Destinasi Tujuan"), 0, row);
        form.add(destinationCombo, 1, row++);

        form.add(new Label("Transportasi"), 0, row);
        form.add(transportCombo, 1, row++);

        form.add(new Label("Akomodasi"), 0, row);
        form.add(accomCombo, 1, row++);

        form.add(new Label("Jumlah Orang"), 0, row);
        form.add(peopleField, 1, row++);

        form.add(new Label("Jumlah Malam"), 0, row);
        form.add(nightsField, 1, row++);

        form.add(new Label("Anggaran (Rp)"), 0, row);
        form.add(budgetField, 1, row++);

        form.add(new Label("Opsi Perjalanan"), 0, row);
        form.add(roundTripCheck, 1, row++);

        form.add(new Label("Preferensi Aktivitas"), 0, row);
        form.add(prefPane, 1, row++);

        Button createBtn = new Button("Buat Rencana Baru");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        UiHelper.stylePrimaryButton(createBtn);
        createBtn.setOnAction(e -> handleCreatePlan());

        VBox leftCard = UiHelper.createCard(
                12,
                UiHelper.sectionTitle("Buat Rencana Perjalanan Baru"),
                UiHelper.mutedLabel("Pilih destinasi, transportasi, akomodasi, serta batas anggaran Anda."),
                new Separator(),
                form,
                createBtn
        );
        HBox.setHgrow(leftCard, Priority.ALWAYS);

        // Panel kanan: daftar rencana tersimpan (ListView)
        plansListView = new ListView<>();
        plansListView.setPrefWidth(350);
        plansListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(TripPlan item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String destName = (item.getDestination() != null) ? item.getDestination().getCity() : "-";
                    String budgetStr = (item.getBudget() != null)
                            ? UiHelper.formatRupiah(item.getBudget().getTotal()) : "-";
                    setText(item.getId() + "  •  " + destName + " [" + item.getStatus() + "]\n"
                            + item.getPeople() + " orang, " + item.getNights() + " malam  |  Anggaran: " + budgetStr);
                }
            }
        });
        UiHelper.growVertically(plansListView);

        Button selectPlanBtn = new Button("Jadikan Rencana Aktif");
        selectPlanBtn.setMaxWidth(Double.MAX_VALUE);
        UiHelper.styleSecondaryButton(selectPlanBtn);
        selectPlanBtn.setOnAction(e -> {
            TripPlan selected = plansListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiHelper.showWarning("Pilih Rencana", "Silakan pilih salah satu rencana dari daftar.");
                return;
            }
            context.setActivePlan(selected);
            UiHelper.showInfo("Rencana Aktif", "Rencana " + selected.getId() + " sekarang aktif.");
        });

        VBox rightCard = UiHelper.createCard(
                10,
                UiHelper.sectionTitle("Daftar Rencana Tersimpan"),
                UiHelper.mutedLabel("Pilih rencana yang ingin ditinjau atau diubah pada tab lainnya."),
                plansListView,
                selectPlanBtn
        );
        rightCard.setMinWidth(340);
        rightCard.setPrefWidth(370);

        refreshPlansList();

        HBox root = new HBox(16, leftCard, rightCard);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: " + UiHelper.SECONDARY_BLUSH + ";");
        return root;
    }

    /** Memfilter transportasi & akomodasi sesuai kota destinasi terpilih */
    private void updateTransportAndAccomOptions() {
        Destination dest = destinationCombo.getValue();
        if (dest == null) {
            transportCombo.setItems(FXCollections.observableArrayList());
            accomCombo.setItems(FXCollections.observableArrayList());
            return;
        }
        String city = dest.getCity();
        List<Transportation> filteredT = context.getPlanner().getTransportCatalog().stream()
                .filter(t -> t.getDestination() != null && t.getDestination().equalsIgnoreCase(city))
                .collect(Collectors.toList());
        List<Accommodation> filteredA = context.getPlanner().getAccomCatalog().stream()
                .filter(a -> a.getCity() != null && a.getCity().equalsIgnoreCase(city))
                .collect(Collectors.toList());

        transportCombo.setItems(FXCollections.observableArrayList(filteredT));
        accomCombo.setItems(FXCollections.observableArrayList(filteredA));

        if (!filteredT.isEmpty()) transportCombo.getSelectionModel().selectFirst();
        if (!filteredA.isEmpty()) accomCombo.getSelectionModel().selectFirst();
    }

    /** Menangani pembuatan rencana baru dan menampilkan error di Alert bila gagal */
    private void handleCreatePlan() {
        try {
            String travelerName = travelerField.getText() == null ? "" : travelerField.getText().trim();
            if (travelerName.isEmpty()) {
                throw new InvalidPlanException("Nama traveler tidak boleh kosong.");
            }
            Traveler traveler = new Traveler("T-" + (context.getPlanner().getPlans().size() + 1), travelerName);
            for (CheckBox cb : prefChecks) {
                if (cb.isSelected()) {
                    traveler.addPreference(cb.getText());
                }
            }

            int people = Integer.parseInt(peopleField.getText().trim());
            int nights = Integer.parseInt(nightsField.getText().trim());
            double budget = Double.parseDouble(budgetField.getText().trim());

            TripPlan created = context.getPlanner().createPlan(
                    null,
                    traveler,
                    destinationCombo.getValue(),
                    transportCombo.getValue(),
                    accomCombo.getValue(),
                    budget,
                    people,
                    nights,
                    roundTripCheck.isSelected()
            );

            context.saveAllPlans();
            context.setActivePlan(created);
            UiHelper.showInfo("Berhasil",
                    "Rencana " + created.getId() + " berhasil dibuat dan disimpan sebagai DRAFT.");
        } catch (NumberFormatException ex) {
            UiHelper.showError("Input Angka Tidak Valid",
                    "Jumlah orang, jumlah malam, dan anggaran harus berupa angka yang valid.");
        } catch (InvalidPlanException | IllegalArgumentException ex) {
            UiHelper.showError("Rencana Tidak Valid", ex.getMessage());
        } catch (Exception ex) {
            UiHelper.showError("Gagal Membuat Rencana", ex.getMessage());
        }
    }

    private void refreshPlansList() {
        if (plansListView == null) return;
        plansListView.setItems(FXCollections.observableArrayList(context.getPlanner().getPlans()));
        if (context.getActivePlan() != null) {
            plansListView.getSelectionModel().select(context.getActivePlan());
        }
    }
}
