package travelplanner.model;

import java.util.HashSet;
import java.util.Set;

/**
 * Merepresentasikan pengguna (traveler) yang membuat rencana perjalanan.
 * Menerapkan konsep PBO:
 *  - Encapsulation : atribut private dengan getter/setter.
 *  - Collection    : menggunakan HashSet untuk menyimpan preferensi kategori unik.
 */
public class Traveler {

    private String id;
    private String name;
    // Collection: HashSet menyimpan kategori favorit tanpa duplikasi
    private Set<String> preferences;

    /** Konstruktor default untuk deserialisasi JSON (Gson) */
    public Traveler() {
        this.preferences = new HashSet<>();
    }

    /** Konstruktor berparameter dengan validasi data traveler */
    public Traveler(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID traveler tidak boleh kosong.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama traveler tidak boleh kosong.");
        }
        this.id = id;
        this.name = name;
        this.preferences = new HashSet<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Set<String> getPreferences() { return preferences; }
    public void setPreferences(Set<String> preferences) {
        this.preferences = (preferences != null) ? preferences : new HashSet<>();
    }

    /** Menambah kategori preferensi aktivitas */
    public void addPreference(String category) {
        if (category != null && !category.isBlank()) {
            this.preferences.add(category);
        }
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
