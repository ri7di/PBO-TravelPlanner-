package travelplanner.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Rencana aktivitas untuk satu hari perjalanan.
 * Menerapkan konsep PBO:
 *  - Composition : dimiliki sepenuhnya oleh TripPlan (TripPlan ◆— ItineraryDay).
 *  - Aggregation : menampung referensi ke objek Activity (maks. 3 per hari, BR-06).
 *  - Collection  : menggunakan ArrayList untuk urutan aktivitas harian.
 */
public class ItineraryDay {

    public static final int MAX_ACTIVITIES = 3;

    private int dayNumber;
    // Aggregation (ItineraryDay o— Activity)
    private List<Activity> activities;

    /** Konstruktor default untuk deserialisasi JSON (Gson) */
    public ItineraryDay() {
        this.activities = new ArrayList<>();
    }

    /** Konstruktor berparameter dengan validasi nomor hari */
    public ItineraryDay(int dayNumber) {
        if (dayNumber < 1) {
            throw new IllegalArgumentException("Nomor hari harus minimal 1.");
        }
        this.dayNumber = dayNumber;
        this.activities = new ArrayList<>();
    }

    /**
     * Menambahkan aktivitas ke hari ini (maksimal 3 aktivitas sesuai BR-06).
     * Mengabaikan jika aktivitas null atau kapasitas harian sudah penuh.
     */
    public void addActivity(Activity activity) {
        if (activity != null && activities.size() < MAX_ACTIVITIES) {
            activities.add(activity);
        }
    }

    /** Menghapus aktivitas dari hari ini */
    public boolean removeActivity(Activity activity) {
        return activities.remove(activity);
    }

    public int getDayNumber() { return dayNumber; }
    public void setDayNumber(int dayNumber) {
        if (dayNumber < 1) {
            throw new IllegalArgumentException("Nomor hari harus minimal 1.");
        }
        this.dayNumber = dayNumber;
    }

    public List<Activity> getActivities() { return activities; }
    public void setActivities(List<Activity> activities) {
        this.activities = (activities != null) ? activities : new ArrayList<>();
    }
}
