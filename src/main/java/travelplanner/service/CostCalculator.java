package travelplanner.service;

import travelplanner.model.Activity;
import travelplanner.model.ItineraryDay;
import travelplanner.model.TripPlan;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Menghitung total dan rincian biaya sebuah TripPlan (BR-01 s.d. BR-04).
 * Menerapkan konsep PBO:
 *  - Dependency   : dipakai oleh TravelPlanner dan AlternativeFinder.
 *  - Polymorphism : memanggil Transportation.calculateCost() dan
 *                   Accommodation.calculateCost() tanpa perlu tahu subclass konkretnya.
 */
public class CostCalculator {

    public static final String KEY_TRANSPORT     = "transportasi";
    public static final String KEY_ACCOMMODATION = "akomodasi";
    public static final String KEY_ACTIVITY      = "aktivitas";

    /**
     * Hitung total biaya = biaya transportasi + biaya akomodasi + biaya seluruh aktivitas (BR-01).
     *
     * @throws IllegalArgumentException jika plan bernilai null
     */
    public double calculateTotal(TripPlan plan) {
        Map<String, Double> breakdown = calculateBreakdown(plan);
        double total = 0;
        for (double cost : breakdown.values()) {
            total += cost;
        }
        return total;
    }

    /**
     * Hitung rincian biaya per komponen:
     *  - BR-02: Transportasi (dikali 2 jika pulang-pergi / roundTrip = true)
     *  - BR-03: Akomodasi (Hotel per kamar ceil(orang/2); Hostel per tempat tidur)
     *  - BR-04: Aktivitas = harga × jumlahOrang untuk tiap aktivitas di seluruh hari
     *
     * @return Map berisi rincian biaya (tidak pernah null)
     * @throws IllegalArgumentException jika plan bernilai null
     */
    public Map<String, Double> calculateBreakdown(TripPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("TripPlan tidak boleh null.");
        }

        // Collection: LinkedHashMap menjaga urutan komponen biaya
        Map<String, Double> breakdown = new LinkedHashMap<>();

        // BR-02: Biaya transportasi (Polymorphism via Transportation.calculateCost)
        double transportCost = 0;
        if (plan.getTransportation() != null) {
            transportCost = plan.getTransportation()
                    .calculateCost(plan.getPeople(), plan.getNights());
            if (plan.isRoundTrip()) {
                transportCost *= 2;
            }
        }
        breakdown.put(KEY_TRANSPORT, transportCost);

        // BR-03: Biaya akomodasi (Polymorphism via Accommodation.calculateCost)
        double accomCost = 0;
        if (plan.getAccommodation() != null) {
            accomCost = plan.getAccommodation()
                    .calculateCost(plan.getPeople(), plan.getNights());
        }
        breakdown.put(KEY_ACCOMMODATION, accomCost);

        // BR-04: Biaya aktivitas = harga × jumlahOrang untuk seluruh aktivitas pada semua hari
        double activityCost = 0;
        if (plan.getDays() != null) {
            for (ItineraryDay day : plan.getDays()) {
                if (day != null && day.getActivities() != null) {
                    for (Activity act : day.getActivities()) {
                        if (act != null) {
                            activityCost += act.getPrice() * plan.getPeople();
                        }
                    }
                }
            }
        }
        breakdown.put(KEY_ACTIVITY, activityCost);

        return breakdown;
    }
}
