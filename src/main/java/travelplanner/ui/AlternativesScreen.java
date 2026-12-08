package travelplanner.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import travelplanner.exception.NoAlternativeFoundException;
import travelplanner.model.*;
import travelplanner.service.CostCalculator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Tab 4: Simulasi perubahan harga/jadwal dan daftar rencana alternatif terurut biaya terendah (BR-07, BR-08).
 * Menggunakan ComboBox, TableView, dan Alert untuk menangani NoAlternativeFoundException.
 */
public class AlternativesScreen {

    private final PlannerContext context;

    private Label activeStatusLabel;
    private Label statusBadge;
    private ComboBox<ChangeType> changeTypeCombo;
    private ComboBox<TargetOption> targetCombo;
    private Label valueLabel;
    private TextField valueField;
    private TableView<TripPlan> alternativesTable;

    public AlternativesScreen(PlannerContext context) {
        this.context = context;
        context.addRefreshListener(this::refreshView);
    }

    /** Membangun layout Tab "Perubahan dan Alternatif" secara manual (tanpa FXML) */
    public Node buildView() {
        activeStatusLabel = new Label();
        activeStatusLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: " + UiHelper.PRIMARY_MAROON + ";");

        statusBadge = new Label("DRAFT");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox statusHeader = new HBox(12, activeStatusLabel, spacer, statusBadge);
        statusHeader.setAlignment(Pos.CENTER_LEFT);

        changeTypeCombo = new ComboBox<>(FXCollections.observableArrayList(ChangeType.values()));
        changeTypeCombo.getSelectionModel().select(ChangeType.HARGA_BARU);
        changeTypeCombo.setPrefWidth(280);

        targetCombo = new ComboBox<>();
        targetCombo.setPrefWidth(380);

        valueLabel = new Label("Harga Baru (Rp):");
        valueField = new TextField("3000000");
        valueField.setPrefWidth(280);

        changeTypeCombo.setOnAction(e -> updateValuePrompt());

        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(10);
        form.add(new Label("Jenis Perubahan:"), 0, 0);
        form.add(changeTypeCombo, 1, 0);
        form.add(new Label("Target Komponen:"), 0, 1);
        form.add(targetCombo, 1, 1);
        form.add(valueLabel, 0, 2);
        form.add(valueField, 1, 2);

        Button simulateBtn = new Button("Simulasikan Perubahan & Cari Alternatif");
        UiHelper.styleAccentButton(simulateBtn);
        simulateBtn.setOnAction(e -> handleSimulateChange());
        form.add(simulateBtn, 1, 3);

        VBox simCard = UiHelper.createCard(
                10,
                UiHelper.sectionTitle("Simulasi Perubahan Harga / Jadwal (BR-07 & BR-08)"),
                statusHeader,
                new Separator(),
                form
        );

        // TableView daftar alternatif terurut dari biaya terendah
        alternativesTable = new TableView<>();
        alternativesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        CostCalculator calc = context.getPlanner().getCalculator();

        TableColumn<TripPlan, String> idCol = new TableColumn<>("ID Alternatif");
        idCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getId()));

        TableColumn<TripPlan, String> transCol = new TableColumn<>("Transportasi");
        transCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getTransportation() != null
                        ? c.getValue().getTransportation().getDescription() : "-"));

        TableColumn<TripPlan, String> accomCol = new TableColumn<>("Akomodasi");
        accomCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getAccommodation() != null
                        ? c.getValue().getAccommodation().getDescription() : "-"));

        TableColumn<TripPlan, String> totalCol = new TableColumn<>("Total Biaya");
        totalCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                UiHelper.formatRupiah(calc.calculateTotal(c.getValue()))));

        TableColumn<TripPlan, String> remainCol = new TableColumn<>("Sisa Anggaran");
        remainCol.setCellValueFactory(c -> {
            double total = calc.calculateTotal(c.getValue());
            double rem = c.getValue().getBudget().getTotal() - total;
            return new ReadOnlyStringWrapper(UiHelper.formatRupiah(rem));
        });

        alternativesTable.getColumns().addAll(List.of(idCol, transCol, accomCol, totalCol, remainCol));
        UiHelper.growVertically(alternativesTable);

        Button applyAltBtn = new Button("Gunakan Alternatif Terpilih");
        UiHelper.styleSuccessButton(applyAltBtn);
        applyAltBtn.setOnAction(e -> handleApplySelectedAlternative());

        VBox tableCard = UiHelper.createCard(
                10,
                UiHelper.sectionTitle("Daftar Alternatif (Terurut Biaya Terendah)"),
                UiHelper.mutedLabel("Hanya menampilkan kombinasi tujuan sama dengan total biaya ≤ anggaran."),
                alternativesTable,
                applyAltBtn
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        VBox root = new VBox(14, simCard, tableCard);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: " + UiHelper.SECONDARY_BLUSH + ";");

        refreshView();
        return root;
    }

    private void updateValuePrompt() {
        ChangeType type = changeTypeCombo.getValue();
        if (type == ChangeType.JADWAL_BERUBAH) {
            valueLabel.setText("Jadwal Baru (ISO):");
            valueField.setText("2026-12-21T14:00:00");
        } else {
            valueLabel.setText("Harga Baru (Rp):");
            valueField.setText("3000000");
        }
    }

    private void handleSimulateChange() {
        TripPlan plan = context.getActivePlan();
        if (plan == null) {
            UiHelper.showWarning("Belum Ada Rencana", "Buat atau pilih rencana perjalanan terlebih dahulu.");
            return;
        }
        TargetOption target = targetCombo.getValue();
        if (target == null) {
            UiHelper.showWarning("Pilih Target", "Pilih transportasi atau akomodasi target perubahan.");
            return;
        }

        try {
            ChangeType type = changeTypeCombo.getValue();
            PlanChange change;
            if (type == ChangeType.HARGA_BARU) {
                double newPrice = Double.parseDouble(valueField.getText().trim());
                change = new PlanChange(ChangeType.HARGA_BARU, target.id, newPrice);
            } else {
                if (!target.isTransport) {
                    throw new IllegalArgumentException("Perubahan jadwal keberangkatan hanya berlaku untuk transportasi.");
                }
                LocalDateTime newDep = LocalDateTime.parse(
                        valueField.getText().trim(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                change = new PlanChange(ChangeType.JADWAL_BERUBAH, target.id, newDep);
            }

            List<TripPlan> alternatives = context.getPlanner().applyChange(plan, change);
            alternativesTable.setItems(FXCollections.observableArrayList(alternatives));
            context.saveAllPlans();
            context.notifyRefresh();

            UiHelper.showInfo("Alternatif Ditemukan",
                    "Status rencana menjadi PERLU_TINJAU.\nDitemukan " + alternatives.size()
                    + " alternatif dalam anggaran (diurutkan dari termurah).");
        } catch (NoAlternativeFoundException ex) {
            alternativesTable.setItems(FXCollections.observableArrayList());
            context.saveAllPlans();
            context.notifyRefresh();
            UiHelper.showError("Tidak Ada Alternatif (BR-08)", ex.getMessage());
        } catch (NumberFormatException ex) {
            UiHelper.showError("Format Harga Tidak Valid", "Masukkan angka harga baru yang valid.");
        } catch (DateTimeParseException ex) {
            UiHelper.showError("Format Jadwal Tidak Valid",
                    "Gunakan format ISO tanggal-waktu, contoh: 2026-12-21T14:00:00");
        } catch (IllegalArgumentException ex) {
            UiHelper.showError("Input Tidak Valid", ex.getMessage());
        } catch (Exception ex) {
            UiHelper.showError("Gagal Simulasi Perubahan", ex.getMessage());
        }
    }

    private void handleApplySelectedAlternative() {
        TripPlan plan = context.getActivePlan();
        TripPlan selectedAlt = alternativesTable.getSelectionModel().getSelectedItem();
        if (plan == null || selectedAlt == null) {
            UiHelper.showWarning("Pilih Alternatif", "Pilih salah satu rencana alternatif dari tabel.");
            return;
        }

        plan.setTransportation(selectedAlt.getTransportation());
        plan.setAccommodation(selectedAlt.getAccommodation());
        plan.getBudget().setSpent(0);
        plan.setStatus(PlanStatus.DRAFT);

        alternativesTable.setItems(FXCollections.observableArrayList());
        context.saveAllPlans();
        context.notifyRefresh();

        UiHelper.showInfo("Alternatif Diterapkan",
                "Transportasi & akomodasi rencana " + plan.getId()
                + " diperbarui. Status kembali DRAFT — silakan konfirmasi ulang di Tab Ringkasan Biaya.");
    }

    private void refreshView() {
        if (activeStatusLabel == null) return;
        TripPlan plan = context.getActivePlan();
        if (plan == null) {
            activeStatusLabel.setText("Belum ada rencana aktif.");
            UiHelper.applyStatusBadge(statusBadge, null);
            targetCombo.setItems(FXCollections.observableArrayList());
            return;
        }

        activeStatusLabel.setText("Rencana Aktif: " + plan.getId()
                + "  •  Anggaran: " + UiHelper.formatRupiah(plan.getBudget().getTotal()));
        UiHelper.applyStatusBadge(statusBadge, plan.getStatus());

        List<TargetOption> options = new java.util.ArrayList<>();
        if (plan.getTransportation() != null) {
            options.add(new TargetOption(
                    plan.getTransportation().getId(),
                    "Transportasi: " + plan.getTransportation().getName()
                            + " (" + UiHelper.formatRupiah(plan.getTransportation().getBasePrice()) + ")",
                    true));
        }
        if (plan.getAccommodation() != null) {
            options.add(new TargetOption(
                    plan.getAccommodation().getId(),
                    "Akomodasi: " + plan.getAccommodation().getName()
                            + " (" + UiHelper.formatRupiah(plan.getAccommodation().getPricePerNight()) + ")",
                    false));
        }
        targetCombo.setItems(FXCollections.observableArrayList(options));
        if (!options.isEmpty()) {
            targetCombo.getSelectionModel().selectFirst();
        }
    }

    /** Item pilihan target pada ComboBox simulasi perubahan */
    private static class TargetOption {
        final String id;
        final String label;
        final boolean isTransport;

        TargetOption(String id, String label, boolean isTransport) {
            this.id = id;
            this.label = label;
            this.isTransport = isTransport;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
