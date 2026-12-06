package travelplanner.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Destinasi wisata tujuan perjalanan.
 * Menerapkan konsep PBO:
 *  - Encapsulation : seluruh atribut private, diakses via getter/setter.
 *  - Aggregation   : Destination memiliki daftar Activity; objek Activity
 *                    tetap dapat berdiri sendiri di luar Destination.
 *  - Constructor   : validasi data wajib saat objek dibuat.
 */
public class Destination {

    // Encapsulation: atribut private
    private String id;
    private String name;
    private String city;
    // Aggregation (Destination o— Activity) + Collection (ArrayList)
    private List<Activity> activities;

    /** Konstruktor default untuk deserialisasi JSON (Gson) */
    public Destination() {
        this.activities = new ArrayList<>();
    }

    /** Konstruktor berparameter dengan validasi input dasar */
    public Destination(String id, String name, String city) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID destinasi tidak boleh kosong.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama destinasi tidak boleh kosong.");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Kota destinasi tidak boleh kosong.");
        }
        this.id = id;
        this.name = name;
        this.city = city;
        this.activities = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public List<Activity> getActivities() { return activities; }
    public void setActivities(List<Activity> activities) {
        this.activities = (activities != null) ? activities : new ArrayList<>();
    }

    /** Menambahkan aktivitas ke destinasi (Aggregation) */
    public void addActivity(Activity activity) {
        if (activity != null) {
            this.activities.add(activity);
        }
    }

    @Override
    public String toString() {
        return name + " (" + city + ")";
    }
}
