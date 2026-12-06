package travelplanner.model;

import travelplanner.contract.Priceable;
import java.time.LocalDateTime;

/**
 * //Kelas abstrak dasar untuk semua jenis transportasi.
 *
 * [Abstraction] Transportation tidak dapat diinstansiasi langsung.
 * Ia mendefinisikan "kontrak" bahwa setiap transportasi WAJIB punya
 * calculateCost() (via keyword abstract) dan atribut umum (id, name, dll.).
 * Detail implementasi hitung biaya diserahkan ke subclass masing-masing.
 *
 * [Inheritance] Flight, Train, Bus semuanya 'extends Transportation'.
 * Mereka mewarisi seluruh atribut dan method di kelas ini secara otomatis.
 * Kode tidak perlu diulang di tiap subclass (DRY – Don't Repeat Yourself).
 *
 * [Polymorphism] calculateCost() dideklarasikan abstract di sini, lalu
 * di-override oleh setiap subclass dengan rumus yang berbeda.
 * Service dapat memproses List<Transportation> berisi Flight/Train/Bus
 * seragam tanpa perlu tahu tipe konkret setiap objek.
 *
 * [Realization] implements Priceable — Transportation memenuhi kontrak
 * interface Priceable (calculateCost harus ada).
 */
public abstract class Transportation implements Priceable { // [Abstraction + Realization]

    // [Encapsulation] Semua atribut private; diakses hanya melalui getter/setter.
    // Subclass tidak bisa mengakses langsung — harus lewat getBasePrice(), dll.
    private String id;
    private String name;
    private String origin;
    private String destination;
    private double basePrice; // per orang, sekali jalan (pulang-pergi di CostCalculator)
    private LocalDateTime departure;

    /** Konstruktor default — dibutuhkan Gson untuk deserialisasi JSON */
    public Transportation() {
    }

    /**
     * Konstruktor berparameter.
     * [Inheritance] Dipanggil oleh subclass via super(id, name, ...) agar
     * atribut induk terisi tanpa perlu mendefinisikan ulang di setiap subclass.
     */
    public Transportation(String id, String name, String origin, String destination,
            double basePrice, LocalDateTime departure) {
        this.id = id;
        this.name = name;
        this.origin = origin;
        this.destination = destination;
        this.basePrice = basePrice;
        this.departure = departure;
    }

    /**
     * [Abstraction + Polymorphism] Dideklarasikan abstract:
     * - Tiap subclass WAJIB mengimplementasikan rumus biayanya sendiri.
     * - Pemanggil cukup tahu method ini ada; tidak perlu tahu rumus detailnya.
     * - Java memilih implementasi yang tepat saat runtime (dynamic dispatch).
     *
     * @param people jumlah penumpang
     * @param nights jumlah malam (umumnya tidak dipakai transportasi, tapi wajib
     *               ada dari Priceable)
     * @return biaya transportasi (sekali jalan; pulang-pergi dikali 2 oleh
     *         CostCalculator)
     */
    @Override
    public abstract double calculateCost(int people, int nights);

    /**
     * Deskripsi teks transportasi. Dapat di-override subclass (Polymorphism).
     * [Inheritance] Subclass memanggil super.getDescription() untuk memakai logika
     * ini.
     */
    public String getDescription() {
        return name + " (" + origin + " → " + destination + ")";
    }

    // --- Getter & Setter (Encapsulation) ---
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public LocalDateTime getDeparture() {
        return departure;
    }

    public void setDeparture(LocalDateTime dep) {
        this.departure = dep;
    }
}
