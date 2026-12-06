package travelplanner.service;

import travelplanner.exception.NoAlternativeFoundException;
import travelplanner.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Mencari rencana alternatif saat harga atau jadwal berubah (BR-08).
 * Menerapkan konsep PBO:
 *  - Dependency         : menggunakan CostCalculator untuk menghitung biaya kandidat.
 *  - Collection         : menggunakan PriorityQueue dengan Comparator agar hasil terurut
 *                         dari total biaya terendah.
 *  - Exception Handling : melempar NoAlternativeFoundException jika tidak ada alternatif
 *                         (tidak pernah mengembalikan null).
 */
public class AlternativeFinder {

    private final CostCalculator calculator;

    public AlternativeFinder(CostCalculator calculator) {
        if (calculator == null) {
            throw new IllegalArgumentException("CostCalculator tidak boleh null.");
        }
        this.calculator = calculator;
    }

    /**
     * Cari alternatif rencana dengan syarat BR-08:
     *  1. Tujuan sama dengan rencana asli
     *  2. Total biaya ≤ anggaran rencana asli
     *  3. Diurutkan dari total biaya terendah
     *
     * @throws NoAlternativeFoundException jika tidak ada alternatif dalam anggaran
     * @throws IllegalArgumentException    jika original, destination, atau budget null
     */
    public List<TripPlan> findAlternatives(TripPlan original,
                                           List<Transportation> transportOptions,
                                           List<Accommodation> accomOptions)
            throws NoAlternativeFoundException {

        if (original == null) {
            throw new IllegalArgumentException("TripPlan asli tidak boleh null.");
        }
        if (original.getDestination() == null || original.getBudget() == null) {
            throw new IllegalArgumentException("Destinasi dan anggaran rencana asli harus tersedia.");
        }

        double maxBudget = original.getBudget().getTotal();
        Destination targetDest = original.getDestination();

        // Collection: PriorityQueue mengurutkan kandidat dari biaya terendah secara otomatis
        PriorityQueue<TripPlan> queue = new PriorityQueue<>(
                Comparator.comparingDouble(calculator::calculateTotal)
        );

        if (transportOptions != null && accomOptions != null) {
            int altIndex = 1;
            for (Transportation t : transportOptions) {
                if (t == null || !matchesDestination(t.getDestination(), targetDest)) {
                    continue;
                }
                for (Accommodation a : accomOptions) {
                    if (a == null || !matchesDestination(a.getCity(), targetDest)) {
                        continue;
                    }
                    TripPlan candidate = buildCandidate(original, t, a, altIndex);
                    double totalCost = calculator.calculateTotal(candidate);
                    if (totalCost <= maxBudget) {
                        queue.add(candidate);
                        altIndex++;
                    }
                }
            }
        }

        if (queue.isEmpty()) {
            throw new NoAlternativeFoundException(
                "Tidak ada alternatif rencana ke " + targetDest.getCity()
                + " dalam anggaran Rp " + (long) maxBudget);
        }

        // Keluarkan seluruh elemen dari PriorityQueue agar urutan terendah ke tertinggi pasti terjaga
        List<TripPlan> sortedAlternatives = new ArrayList<>(queue.size());
        while (!queue.isEmpty()) {
            sortedAlternatives.add(queue.poll());
        }
        return sortedAlternatives;
    }

    /** Pastikan kota/tujuan transportasi dan akomodasi cocok dengan tujuan rencana asli (BR-08) */
    private boolean matchesDestination(String locationName, Destination targetDest) {
        if (locationName == null) {
            return false;
        }
        String normalized = locationName.trim();
        boolean matchCity = targetDest.getCity() != null
                && normalized.equalsIgnoreCase(targetDest.getCity().trim());
        boolean matchName = targetDest.getName() != null
                && normalized.equalsIgnoreCase(targetDest.getName().trim());
        return matchCity || matchName;
    }

    /** Bangun kandidat TripPlan baru dengan Budget baru (Composition) */
    private TripPlan buildCandidate(TripPlan original,
                                    Transportation t,
                                    Accommodation a,
                                    int altIndex) {
        Budget freshBudget = new Budget(original.getBudget().getTotal());
        TripPlan candidate = new TripPlan(
                original.getId() + "-alt-" + altIndex,
                original.getTraveler(),
                original.getDestination(),
                t,
                a,
                freshBudget,
                original.getPeople(),
                original.getNights(),
                original.isRoundTrip()
        );
        candidate.setDays(new ArrayList<>(original.getDays()));
        candidate.setStatus(PlanStatus.DRAFT);
        return candidate;
    }
}
