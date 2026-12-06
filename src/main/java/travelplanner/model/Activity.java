package travelplanner.model;

/**
 * Aktivitas wisata pada suatu destinasi.
 * Kategori: ALAM, BUDAYA, KULINER, BELANJA, PETUALANGAN.
 * Menerapkan konsep PBO:
 *  - Class & Constructor : validasi harga dan durasi saat pembuatan objek.
 *  - Encapsulation       : atribut private dengan getter/setter.
 */
public class Activity {

    private String id;
    private String name;
    private String category;
    private double price;           // biaya per orang (Rupiah)
    private int durationHours;

    /** Konstruktor default untuk deserialisasi JSON (Gson) */
    public Activity() {}

    /** Konstruktor berparameter dengan validasi nilai (Class & Constructor) */
    public Activity(String id, String name, String category,
                    double price, int durationHours) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID aktivitas tidak boleh kosong.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama aktivitas tidak boleh kosong.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Harga aktivitas tidak boleh negatif.");
        }
        if (durationHours < 1) {
            throw new IllegalArgumentException("Durasi aktivitas minimal 1 jam.");
        }
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.durationHours = durationHours;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getDurationHours() { return durationHours; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }

    @Override
    public String toString() {
        return name + " [" + category + "] - Rp " + (long) price;
    }
}
