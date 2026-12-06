package travelplanner.model;

import java.time.LocalDateTime;

/**
 * Transportasi jenis kereta api.
 *
 * [Inheritance] Train mewarisi Transportation — mendapatkan id, name, origin,
 *   destination, basePrice, departure, dan semua getter/setter secara otomatis.
 *
 * [Polymorphism] calculateCost() di-override dengan rumus kereta:
 *   basePrice dikalikan langsung dengan jumlah penumpang tanpa biaya tambahan,
 *   berbeda dengan Flight (ada baggageFee) dan Bus (ada diskon grup).
 *   Ketiga kelas dapat disimpan dalam List<Transportation> dan diproses seragam.
 *
 * Rumus (spec BR-02):
 *   biaya = basePrice × people
 */
public class Train extends Transportation {   // [Inheritance] extends Transportation

    /**
     * Kelas layanan kereta. Nilai valid: "EKONOMI", "BISNIS", "EKSEKUTIF".
     * Atribut tambahan yang tidak ada di kelas induk.
     */
    private String travelClass;

    /** Konstruktor default — dibutuhkan Gson */
    public Train() {}

    /**
     * [Inheritance] super() mengisi atribut warisan dari Transportation.
     * Train hanya perlu menambahkan travelClass.
     */
    public Train(String id, String name, String origin, String destination,
                 double basePrice, LocalDateTime departure, String travelClass) {
        super(id, name, origin, destination, basePrice, departure); // [Inheritance]
        this.travelClass = travelClass;
    }

    /**
     * [Polymorphism] Override calculateCost() — rumus kereta lebih sederhana dari pesawat:
     * tidak ada biaya tambahan, cukup basePrice × people.
     * Meski sederhana, method ini WAJIB di-override karena calculateCost()
     * dideklarasikan abstract di Transportation.
     */
    @Override
    public double calculateCost(int people, int nights) {
        // Rumus spec: basePrice × people (nights tidak dipakai untuk transportasi)
        return getBasePrice() * people;
    }

    /**
     * [Polymorphism] Override getDescription() — menambahkan label kelas layanan.
     * [Inheritance] super.getDescription() dipanggil untuk memakai logika induk.
     */
    @Override
    public String getDescription() {
        return "[Kereta " + travelClass + "] " + super.getDescription(); // [Inheritance]
    }

    // --- Getter & Setter (Encapsulation) ---
    public String getTravelClass()                       { return travelClass; }
    public void   setTravelClass(String travelClass)     { this.travelClass = travelClass; }
}
