package travelplanner.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import travelplanner.exception.BudgetExceededException;
import travelplanner.model.TripPlan;
import travelplanner.service.CostCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tab 3: Ringkasan rincian biaya, pemantauan sisa anggaran, dan konfirmasi rencana.
 * Menggunakan TableView dan Alert untuk menangani BudgetExceededException.
 */
public class CostSummaryScreen {

    private final PlannerContext context;

    private Label summaryHeaderLabel;
    private Label budgetInfoLabel;
    private Label statusBadge;
    private Label remainingLabel;
    private TableView<CostRow> costTable;

    public CostSummaryScreen(PlannerContext context) {
        this.context = context;
        context.addRefreshListener(this::refreshView);
    }

    /** Membangun layout Tab "Ringkasan Biaya" secara manual (tanpa FXML) */
    public Node buildView() {
        summaryHeaderLabel = new Label();
        summaryHeaderLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: " + UiHelper.PRIMARY_MAROON + ";");

        budgetInfoLabel = UiHelper.mutedLabel("-");

        statusBadge = new Label("DRAFT");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        VBox infoCol = new VBox(4, summaryHeaderLabel, budgetInfoLabel);
        HBox infoRow = new HBox(12, infoCol, headerSpacer, statusBadge);
        infoRow.setAlignment(Pos.CENTER_LEFT);
        VBox infoCard = UiHelper.createCard(8, infoRow);

        costTable = new TableView<>();
        costTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<CostRow, String> compCol = new TableColumn<>("Komponen Biaya");
        compCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().component));

        TableColumn<CostRow, String> detailCol = new TableColumn<>("Keterangan");
        detailCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().detail));

        TableColumn<CostRow, String> amountCol = new TableColumn<>("Nominal");
        amountCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().amountText));

        costTable.getColumns().addAll(List.of(compCol, detailCol, amountCol));
        UiHelper.growVertically(costTable);

        VBox tableCard = UiHelper.createCard(
                10,
                UiHelper.sectionTitle("Rincian Biaya Perjalanan"),
                costTable
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        remainingLabel = new Label();
        remainingLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);

        Button confirmBtn = new Button("Konfirmasi Rencana");
        UiHelper.stylePrimaryButton(confirmBtn);
        confirmBtn.setOnAction(e -> handleConfirmPlan());

        HBox footerRow = new HBox(16, remainingLabel, footerSpacer, confirmBtn);
        footerRow.setAlignment(Pos.CENTER_LEFT);
        VBox footerCard = UiHelper.createCard(8, footerRow);

        VBox root = new VBox(14, infoCard, tableCard, footerCard);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: " + UiHelper.SECONDARY_BLUSH + ";");

        refreshView();
        return root;
    }

    /** Memproses konfirmasi rencana dan menampilkan BudgetExceededException di Alert */
    private void handleConfirmPlan() {
        TripPlan plan = context.getActivePlan();
        if (plan == null) {
            UiHelper.showWarning("Belum Ada Rencana", "Buat atau pilih rencana perjalanan terlebih dahulu.");
            return;
        }
        try {
            context.getPlanner().confirmPlan(plan);
            context.saveAllPlans();
            context.notifyRefresh();
            UiHelper.showInfo("Rencana Dikonfirmasi",
                    "Rencana " + plan.getId() + " berhasil dikonfirmasi!\nSisa anggaran: "
                    + UiHelper.formatRupiah(plan.getBudget().getRemaining()));
        } catch (BudgetExceededException ex) {
            UiHelper.showError("Anggaran Terlampaui (BR-05)", ex.getMessage());
        } catch (Exception ex) {
            UiHelper.showError("Gagal Konfirmasi", ex.getMessage());
        }
    }

    private void refreshView() {
        if (costTable == null) return;
        TripPlan plan = context.getActivePlan();
        if (plan == null) {
            summaryHeaderLabel.setText("Belum ada rencana aktif.");
            budgetInfoLabel.setText("Pilih atau buat rencana baru di tab Buat Rencana.");
            UiHelper.applyStatusBadge(statusBadge, null);
            remainingLabel.setText("Sisa Anggaran: -");
            costTable.setItems(FXCollections.observableArrayList());
            return;
        }

        String destName = (plan.getDestination() != null) ? plan.getDestination().getName() : "-";
        summaryHeaderLabel.setText("Rencana " + plan.getId() + "  •  " + destName);
        budgetInfoLabel.setText(plan.getPeople() + " orang, " + plan.getNights() + " malam  |  "
                + (plan.isRoundTrip() ? "Pulang-Pergi" : "Sekali Jalan")
                + "  |  Anggaran Total: " + UiHelper.formatRupiah(plan.getBudget().getTotal()));
        UiHelper.applyStatusBadge(statusBadge, plan.getStatus());

        CostCalculator calc = context.getPlanner().getCalculator();
        Map<String, Double> breakdown = calc.calculateBreakdown(plan);
        double total = calc.calculateTotal(plan);
        double remaining = plan.getBudget().getTotal() - total;

        List<CostRow> rows = new ArrayList<>();
        rows.add(new CostRow(
                "Transportasi",
                plan.getTransportation() != null ? plan.getTransportation().getDescription() : "-",
                UiHelper.formatRupiah(breakdown.getOrDefault(CostCalculator.KEY_TRANSPORT, 0.0))));
        rows.add(new CostRow(
                "Akomodasi",
                plan.getAccommodation() != null ? plan.getAccommodation().getDescription() : "-",
                UiHelper.formatRupiah(breakdown.getOrDefault(CostCalculator.KEY_ACCOMMODATION, 0.0))));
        rows.add(new CostRow(
                "Aktivitas",
                plan.getDays().size() + " hari itinerari",
                UiHelper.formatRupiah(breakdown.getOrDefault(CostCalculator.KEY_ACTIVITY, 0.0))));
        rows.add(new CostRow(
                "TOTAL BIAYA",
                "Transportasi + Akomodasi + Aktivitas",
                UiHelper.formatRupiah(total)));

        costTable.setItems(FXCollections.observableArrayList(rows));

        if (remaining >= 0) {
            remainingLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E6F50;");
            remainingLabel.setText("Estimasi Sisa Anggaran: " + UiHelper.formatRupiah(remaining));
        } else {
            remainingLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #B91C1C;");
            remainingLabel.setText("Melebihi Anggaran Sebesar: " + UiHelper.formatRupiah(Math.abs(remaining)));
        }
    }

    /** Baris data sederhana untuk TableView ringkasan biaya */
    private static class CostRow {
        final String component;
        final String detail;
        final String amountText;

        CostRow(String component, String detail, String amountText) {
            this.component = component;
            this.detail = detail;
            this.amountText = amountText;
        }
    }
}
