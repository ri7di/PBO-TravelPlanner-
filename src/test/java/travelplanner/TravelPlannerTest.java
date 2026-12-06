package travelplanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import travelplanner.exception.BudgetExceededException;
import travelplanner.exception.InvalidPlanException;
import travelplanner.exception.NoAlternativeFoundException;
import travelplanner.model.*;
import travelplanner.service.CostCalculator;
import travelplanner.service.TravelPlanner;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pengujian untuk Bab V (10 skenario sesuai PROJECT_SPEC bagian 12, ditambah T-11).
 * Jalankan: klik kanan kelas ini di IntelliJ -> Run 'TravelPlannerTest',
 * atau panel Maven -> Lifecycle -> test.
 */
class TravelPlannerTest {

    private static final double DELTA = 0.001;
    private static final LocalDateTime DEP = LocalDateTime.of(2026, 12, 21, 8, 0);

    private TravelPlanner planner;
    private CostCalculator calculator;
    private Traveler traveler;
    private Destination yogya;

    @BeforeEach
    void setUp() {
        planner = new TravelPlanner();
        calculator = new CostCalculator();
        traveler = new Traveler("T1", "Andi Pratama");
        yogya = new Destination("D1", "Yogyakarta Istimewa", "Yogyakarta");
    }

    // ---- helper pembuat objek ----
    private Train kereta(double harga) {
        return new Train("TR1", "KA Argo Lawu", "Jakarta", "Yogyakarta", harga, DEP, "EKSEKUTIF");
    }

    private Hotel hotelSarapanTermasuk(double hargaMalam) {
        return new Hotel("H1", "Hotel Tentrem", "Yogyakarta", hargaMalam, 4.5, true, 0);
    }

    // T-01
    @Test
    @DisplayName("T-01 Biaya pesawat dihitung benar (termasuk bagasi)")
    void biayaPesawatTermasukBagasi() {
        Flight f = new Flight("F1", "GA-204", "Jakarta", "Yogyakarta", 850000, DEP, "Garuda", 100000);
        // (850.000 + 100.000) x 2 orang = 1.900.000
        assertEquals(1_900_000, f.calculateCost(2, 2), DELTA);
    }

    // T-02
    @Test
    @DisplayName("T-02 Biaya hotel benar untuk jumlah kamar ceil(orang/2)")
    void biayaHotelJumlahKamar() {
        Hotel h = new Hotel("H1", "Hotel Tentrem", "Yogyakarta", 750000, 4.5, false, 50000);
        // 3 orang -> 2 kamar; 750.000 x 2 malam x 2 kamar = 3.000.000
        // sarapan tidak termasuk: 50.000 x 3 orang x 2 malam = 300.000
        assertEquals(3_300_000, h.calculateCost(3, 2), DELTA);
    }

    // T-03
    @Test
    @DisplayName("T-03 Biaya hostel dihitung per orang per malam")
    void biayaHostelPerOrang() {
        Hostel hs = new Hostel("HS1", "Snooze Hostel", "Yogyakarta", 140000, 4.0, 6);
        // 140.000 x 2 malam x 3 orang = 840.000
        assertEquals(840_000, hs.calculateCost(3, 2), DELTA);
    }

    // T-04
    @Test
    @DisplayName("T-04 Total biaya = transportasi + akomodasi + aktivitas")
    void totalBiayaGabungan() throws Exception {
        TripPlan plan = planner.createPlan("P1", traveler, yogya, kereta(450000),
                hotelSarapanTermasuk(750000), 5_000_000, 2, 2, false);
        plan.getDays().get(0).addActivity(new Activity("A1", "Candi Prambanan", "BUDAYA", 75000, 3));
        plan.getDays().get(1).addActivity(new Activity("A2", "Pantai Parangtritis", "ALAM", 25000, 3));

        // transportasi 450.000 x 2 = 900.000
        // akomodasi 750.000 x 2 malam x 1 kamar = 1.500.000
        // aktivitas (75.000 + 25.000) x 2 orang = 200.000
        assertEquals(2_600_000, calculator.calculateTotal(plan), DELTA);
    }

    // T-05
    @Test
    @DisplayName("T-05 Pulang-pergi menggandakan biaya transportasi")
    void pulangPergiDikaliDua() throws Exception {
        TripPlan sekali = planner.createPlan("P1", traveler, yogya, kereta(450000),
                hotelSarapanTermasuk(750000), 5_000_000, 2, 2, false);
        TripPlan pp = planner.createPlan("P2", traveler, yogya, kereta(450000),
                hotelSarapanTermasuk(750000), 5_000_000, 2, 2, true);

        double transSekali = calculator.calculateBreakdown(sekali).get(CostCalculator.KEY_TRANSPORT);
        double transPP = calculator.calculateBreakdown(pp).get(CostCalculator.KEY_TRANSPORT);
        assertEquals(900_000, transSekali, DELTA);
        assertEquals(1_800_000, transPP, DELTA);
    }

    // T-06
    @Test
    @DisplayName("T-06 Rencana dalam anggaran berhasil dikonfirmasi")
    void konfirmasiDalamAnggaran() throws Exception {
        TripPlan plan = planner.createPlan("P1", traveler, yogya, kereta(450000),
                hotelSarapanTermasuk(750000), 5_000_000, 2, 2, false);
        // total = 900.000 + 1.500.000 = 2.400.000 (tanpa aktivitas)
        planner.confirmPlan(plan);

        assertEquals(PlanStatus.DIKONFIRMASI, plan.getStatus());
        assertEquals(2_600_000, plan.getBudget().getRemaining(), DELTA);
    }

    // T-07
    @Test
    @DisplayName("T-07 Rencana melebihi anggaran -> BudgetExceededException")
    void konfirmasiMelebihiAnggaran() throws Exception {
        TripPlan plan = planner.createPlan("P1", traveler, yogya, kereta(450000),
                hotelSarapanTermasuk(750000), 2_000_000, 2, 2, false);
        // total 2.400.000 > anggaran 2.000.000
        assertThrows(BudgetExceededException.class, () -> planner.confirmPlan(plan));
        assertEquals(PlanStatus.DRAFT, plan.getStatus());
    }

    // T-08
    @Test
    @DisplayName("T-08 Malam <= 0 atau anggaran <= 0 -> InvalidPlanException")
    void inputTidakValid() {
        assertThrows(InvalidPlanException.class, () -> planner.createPlan("P1", traveler, yogya,
                kereta(450000), hotelSarapanTermasuk(750000), 5_000_000, 2, 0, false));
        assertThrows(InvalidPlanException.class, () -> planner.createPlan("P2", traveler, yogya,
                kereta(450000), hotelSarapanTermasuk(750000), 0, 2, 2, false));
    }

    // T-09
    @Test
    @DisplayName("T-09 Harga naik -> PERLU_TINJAU dan alternatif terurut dari termurah")
    void hargaNaikAlternatifTerurut() throws Exception {
        Train tr1 = kereta(450000);
        Bus b1 = new Bus("B1", "Rosalia Indah", "Jakarta", "Yogyakarta", 250000, DEP, "Rosalia");
        Flight f1 = new Flight("F1", "GA-204", "Jakarta", "Yogyakarta", 850000, DEP, "Garuda", 0);
        Hotel h1 = hotelSarapanTermasuk(750000);
        Hostel hs1 = new Hostel("HS1", "Snooze Hostel", "Yogyakarta", 140000, 4.0, 6);

        List<Transportation> semuaTransport = new ArrayList<>(List.of(tr1, b1, f1));
        List<Accommodation> semuaAkomodasi = new ArrayList<>(List.of(h1, hs1));

        TripPlan plan = planner.createPlan("P1", traveler, yogya, tr1, h1, 3_000_000, 2, 2, false);
        PlanChange naik = new PlanChange(ChangeType.HARGA_NAIK, "TR1", 600000);

        List<TripPlan> alternatif = planner.applyChange(plan, naik, semuaTransport, semuaAkomodasi);

        assertEquals(PlanStatus.PERLU_TINJAU, plan.getStatus());
        assertFalse(alternatif.isEmpty());
        // alternatif termurah: Bus + Hostel = 450.000 + 560.000 = 1.010.000
        assertEquals(1_010_000, calculator.calculateTotal(alternatif.get(0)), DELTA);
        // seluruh daftar harus terurut naik dan tidak melebihi anggaran
        for (int i = 0; i < alternatif.size(); i++) {
            double total = calculator.calculateTotal(alternatif.get(i));
            assertTrue(total <= 3_000_000 + DELTA);
            if (i > 0) {
                assertTrue(calculator.calculateTotal(alternatif.get(i - 1)) <= total + DELTA);
            }
        }
    }

    // T-10
    @Test
    @DisplayName("T-10 Tidak ada alternatif dalam anggaran -> NoAlternativeFoundException")
    void tidakAdaAlternatif() throws Exception {
        Train tr1 = kereta(450000);
        Bus b1 = new Bus("B1", "Rosalia Indah", "Jakarta", "Yogyakarta", 250000, DEP, "Rosalia");
        Hotel h1 = hotelSarapanTermasuk(750000);
        Hostel hs1 = new Hostel("HS1", "Snooze Hostel", "Yogyakarta", 140000, 4.0, 6);

        List<Transportation> semuaTransport = new ArrayList<>(List.of(tr1, b1));
        List<Accommodation> semuaAkomodasi = new ArrayList<>(List.of(h1, hs1));

        // kombinasi termurah (Bus + Hostel) = 1.010.000 > anggaran 500.000
        TripPlan plan = planner.createPlan("P1", traveler, yogya, tr1, h1, 500_000, 2, 2, false);
        PlanChange naik = new PlanChange(ChangeType.HARGA_NAIK, "TR1", 600000);

        assertThrows(NoAlternativeFoundException.class,
                () -> planner.applyChange(plan, naik, semuaTransport, semuaAkomodasi));
    }

    // T-11 (tambahan)
    @Test
    @DisplayName("T-11 Satu hari maksimal 3 aktivitas (BR-06)")
    void maksimalTigaAktivitasPerHari() {
        ItineraryDay hari = new ItineraryDay(1);
        hari.addActivity(new Activity("A1", "Satu", "ALAM", 10000, 1));
        hari.addActivity(new Activity("A2", "Dua", "ALAM", 10000, 1));
        hari.addActivity(new Activity("A3", "Tiga", "ALAM", 10000, 1));
        hari.addActivity(new Activity("A4", "Empat", "ALAM", 10000, 1));

        assertEquals(3, hari.getActivities().size());
    }
}
