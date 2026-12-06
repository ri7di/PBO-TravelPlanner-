package travelplanner.model;

/**
 * Akomodasi jenis hostel (asrama — harga per tempat tidur).
 *
 * [Inheritance] Hostel mewarisi Accommodation — mendapatkan id, name, city,
 *   pricePerNight, rating, dan semua getter/setter secara otomatis.
 *   Hanya bedPerRoom yang merupakan atribut tambahan khusus Hostel.
 *
 * [Polymorphism] calculateCost() di-override dengan model harga hostel:
 *   setiap orang membayar untuk 1 tempat tidur (pricePerNight per orang),
 *   berbeda dari Hotel yang menghitung per kamar dengan model 2 orang berbagi kamar.
 *   Contoh runtime polymorphism:
 *     Accommodation a = new Hostel(...);
 *     a.calculateCost(4, 3);  // memanggil versi Hostel, bukan Hotel
 *
 * Rumus (spec BR-03):
 *   biaya = pricePerNight × nights × people   (harga per tempat tidur)
 */
public class Hostel extends Accommodation {   // [Inheritance] extends Accommodation

    /**
     * Jumlah tempat tidur per kamar. Tidak dipakai dalam rumus biaya,
     * tapi berguna sebagai informasi kapasitas untuk tampilan UI.
     */
    private int bedPerRoom;

    /** Konstruktor default — dibutuhkan Gson */
    public Hostel() {}

    /**
     * [Inheritance] super() mengisi atribut warisan Accommodation.
     * Hostel hanya menambahkan bedPerRoom.
     */
    public Hostel(String id, String name, String city, double pricePerNight,
                  double rating, int bedPerRoom) {
        super(id, name, city, pricePerNight, rating);   // [Inheritance]
        this.bedPerRoom = bedPerRoom;
    }

    /**
     * [Polymorphism] Override calculateCost() dari Accommodation (abstract).
     *
     * Model hostel: setiap orang membayar sendiri per tempat tidur.
     * Rumus: pricePerNight × nights × people
     *
     * Berbeda dari Hotel (per kamar, 2 orang berbagi):
     *  - 4 orang, 3 malam, Rp 150.000/malam:
     *    Hotel  → ceil(4/2) = 2 kamar → 150.000 × 3 × 2 = Rp 900.000
     *    Hostel → 4 tempat tidur      → 150.000 × 3 × 4 = Rp 1.800.000
     */
    @Override
    public double calculateCost(int people, int nights) {
        // Rumus spec: harga per tempat tidur × jumlah malam × jumlah orang
        return getPricePerNight() * nights * people;
    }

    /**
     * [Polymorphism] Override getDescription() untuk menampilkan kapasitas kamar.
     */
    @Override
    public String getDescription() {
        return "[Hostel] " + getName() + " – " + getCity()
                + " (" + bedPerRoom + " tempat tidur/kamar)";
    }

    // --- Getter & Setter (Encapsulation) ---
    public int  getBedPerRoom()                 { return bedPerRoom; }
    public void setBedPerRoom(int bedPerRoom)   { this.bedPerRoom = bedPerRoom; }
}
