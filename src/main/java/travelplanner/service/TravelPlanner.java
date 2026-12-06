package travelplanner.service;

import travelplanner.exception.BudgetExceededException;
import travelplanner.exception.InvalidPlanException;
import travelplanner.exception.NoAlternativeFoundException;
import travelplanner.model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Orkestrasi utama logika bisnis Smart Travel Planner.
 * Menerapkan konsep PBO:
 *  - Dependency         : bergantung pada CostCalculator dan AlternativeFinder.
 *  - Collection         : HashMap (katalog destinasi) dan ArrayList (rencana & opsi).
 *  - Exception Handling : melempar InvalidPlanException, BudgetExceededException,
 *                         dan NoAlternativeFoundException (tidak pernah return null).
 */
public class TravelPlanner {

    private static final int MAX_ACTIVITIES_PER_DAY = ItineraryDay.MAX_ACTIVITIES;
    private static final int MAX_HOURS_PER_DAY      = 12;

    // Collection: HashMap untuk pencarian cepat destinasi berdasarkan ID
    private final Map<String, Destination> catalog;
    // Collection: ArrayList untuk menyimpan daftar rencana & katalog opsi
    private final List<TripPlan> plans;
    private final List<Transportation> transportCatalog;
    private final List<Accommodation> accomCatalog;

    // Dependency
    private final CostCalculator calculator;
    private final AlternativeFinder finder;

    public TravelPlanner() {
        this.catalog = new HashMap<>();
        this.plans = new ArrayList<>();
        this.transportCatalog = new ArrayList<>();
        this.accomCatalog = new ArrayList<>();
        this.calculator = new CostCalculator();
        this.finder = new AlternativeFinder(calculator);
    }

    /**
     * Membuat rencana perjalanan baru dengan validasi penuh (BR-09).
     *
     * @throws InvalidPlanException jika nights < 1, people < 1, budget ≤ 0, atau entitas wajib null
     */
    public TripPlan createPlan(String id, Traveler traveler, Destination destination,
                               Transportation transportation, Accommodation accommodation,
                               double budgetTotal, int people, int nights, boolean roundTrip)
            throws InvalidPlanException {

        // Validasi BR-09
        if (nights < 1) {
            throw new InvalidPlanException("Jumlah malam harus minimal 1.");
        }
        if (people < 1) {
            throw new InvalidPlanException("Jumlah orang harus minimal 1.");
        }
        if (budgetTotal <= 0) {
            throw new InvalidPlanException("Anggaran harus lebih besar dari 0.");
        }
        if (traveler == null) {
            throw new InvalidPlanException("Data traveler harus diisi.");
        }
        if (destination == null) {
            throw new InvalidPlanException("Destinasi tujuan harus dipilih.");
        }
        if (transportation == null) {
            throw new InvalidPlanException("Transportasi harus dipilih.");
        }
        if (accommodation == null) {
            throw new InvalidPlanException("Akomodasi harus dipilih.");
        }

        String planId = (id == null || id.isBlank()) ? "PLAN-" + (plans.size() + 1) : id;
        Budget budget = new Budget(budgetTotal);
        TripPlan plan = new TripPlan(planId, traveler, destination, transportation,
                                     accommodation, budget, people, nights, roundTrip);

        // Siapkan hari itinerari kosong sejumlah malam (Composition)
        for (int dayNum = 1; dayNum <= nights; dayNum++) {
            plan.addDay(new ItineraryDay(dayNum));
        }

        plans.add(plan);
        return plan;
    }

    /**
     * Menyarankan aktivitas sesuai preferensi kategori traveler dan kapasitas harian (BR-06).
     * Maksimal 3 aktivitas per hari dan total durasi muat per hari.
     *
     * @return daftar aktivitas yang disarankan (tidak pernah null)
     * @throws IllegalArgumentException jika plan, destination, atau traveler null
     */
    public List<Activity> suggestActivities(TripPlan plan) {
        if (plan == null || plan.getDestination() == null || plan.getTraveler() == null) {
            throw new IllegalArgumentException("Plan, destinasi, dan traveler tidak boleh null.");
        }

        Set<String> prefs = plan.getTraveler().getPreferences();
        List<Activity> suggestions = new ArrayList<>();
        int maxTotal = MAX_ACTIVITIES_PER_DAY * Math.max(1, plan.getNights());
        int currentDayCount = 0;
        int currentDayHours = 0;

        for (Activity act : plan.getDestination().getActivities()) {
            if (act == null || !prefs.contains(act.getCategory())) {
                continue;
            }
            // Pastikan aktivitas muat dalam satu hari (BR-06)
            if (act.getDurationHours() > MAX_HOURS_PER_DAY) {
                continue;
            }
            if (currentDayCount >= MAX_ACTIVITIES_PER_DAY
                    || (currentDayHours + act.getDurationHours()) > MAX_HOURS_PER_DAY) {
                // Pindah ke slot hari berikutnya
                currentDayCount = 0;
                currentDayHours = 0;
            }
            if (suggestions.size() >= maxTotal) {
                break;
            }
            suggestions.add(act);
            currentDayCount++;
            currentDayHours += act.getDurationHours();
        }
        return suggestions;
    }

    /**
     * Mengonfirmasi rencana jika total biaya masih dalam anggaran (BR-05).
     * Memanggil Budget.spend() yang akan melempar BudgetExceededException jika melebihi total.
     *
     * @throws BudgetExceededException jika total biaya > anggaran
     */
    public void confirmPlan(TripPlan plan) throws BudgetExceededException {
        if (plan == null || plan.getBudget() == null) {
            throw new IllegalArgumentException("Plan dan budget tidak boleh null.");
        }

        double totalCost = calculator.calculateTotal(plan);
        // Reset spent sebelum mencatat total biaya terbaru agar tidak terhitung ganda
        plan.getBudget().setSpent(0);
        plan.getBudget().spend(totalCost);
        plan.setStatus(PlanStatus.DIKONFIRMASI);
    }

    /**
     * Menerapkan perubahan harga atau jadwal menggunakan katalog internal TravelPlanner (BR-07, BR-08).
     *
     * @throws NoAlternativeFoundException jika tidak ada alternatif dalam anggaran
     */
    public List<TripPlan> applyChange(TripPlan plan, PlanChange change)
            throws NoAlternativeFoundException {
        return applyChange(plan, change, transportCatalog, accomCatalog);
    }

    /**
     * Menerapkan perubahan harga atau jadwal, mengubah status menjadi PERLU_TINJAU,
     * dan mencari rencana alternatif terurut biaya terendah (BR-07, BR-08).
     *
     * @throws NoAlternativeFoundException jika tidak ada alternatif dalam anggaran
     */
    public List<TripPlan> applyChange(TripPlan plan, PlanChange change,
                                      List<Transportation> allTransport,
                                      List<Accommodation> allAccom)
            throws NoAlternativeFoundException {

        if (plan == null || change == null) {
            throw new IllegalArgumentException("Plan dan PlanChange tidak boleh null.");
        }

        applyChangeToPlanAndOptions(plan, change, allTransport, allAccom);
        plan.setStatus(PlanStatus.PERLU_TINJAU);
        if (plan.getBudget() != null) {
            plan.getBudget().setSpent(0);
        }

        return finder.findAlternatives(plan, allTransport, allAccom);
    }

    /** Terapkan perubahan harga/jadwal ke objek pada plan serta opsi ber-ID sama di katalog */
    private void applyChangeToPlanAndOptions(TripPlan plan, PlanChange change,
                                             List<Transportation> allTransport,
                                             List<Accommodation> allAccom) {
        String target = change.getTarget();
        if (change.getType() == ChangeType.HARGA_NAIK) {
            if (plan.getTransportation() != null && target.equals(plan.getTransportation().getId())) {
                plan.getTransportation().setBasePrice(change.getNewPrice());
            } else if (plan.getAccommodation() != null && target.equals(plan.getAccommodation().getId())) {
                plan.getAccommodation().setPricePerNight(change.getNewPrice());
            }
            if (allTransport != null) {
                for (Transportation t : allTransport) {
                    if (t != null && target.equals(t.getId())) {
                        t.setBasePrice(change.getNewPrice());
                    }
                }
            }
            if (allAccom != null) {
                for (Accommodation a : allAccom) {
                    if (a != null && target.equals(a.getId())) {
                        a.setPricePerNight(change.getNewPrice());
                    }
                }
            }
        } else if (change.getType() == ChangeType.JADWAL_BERUBAH) {
            if (plan.getTransportation() != null && target.equals(plan.getTransportation().getId())) {
                plan.getTransportation().setDeparture(change.getNewDeparture());
            }
            if (allTransport != null) {
                for (Transportation t : allTransport) {
                    if (t != null && target.equals(t.getId())) {
                        t.setDeparture(change.getNewDeparture());
                    }
                }
            }
        }
    }

    public void addDestination(Destination destination) {
        if (destination != null && destination.getId() != null) {
            catalog.put(destination.getId(), destination);
        }
    }

    public void addTransportation(Transportation transportation) {
        if (transportation != null) {
            transportCatalog.add(transportation);
        }
    }

    public void addAccommodation(Accommodation accommodation) {
        if (accommodation != null) {
            accomCatalog.add(accommodation);
        }
    }

    public Map<String, Destination> getCatalog() { return catalog; }
    public List<TripPlan> getPlans() { return plans; }
    public List<Transportation> getTransportCatalog() { return transportCatalog; }
    public List<Accommodation> getAccomCatalog() { return accomCatalog; }
    public CostCalculator getCalculator() { return calculator; }
}
