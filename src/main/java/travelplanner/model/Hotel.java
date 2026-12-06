package travelplanner.model;

/**
 * Akomodasi jenis hotel berbintang.
 *
 * [Inheritance] Hotel mewarisi Accommodation — mendapatkan id, name, city,
 *   pricePerNight, rating, dan semua getter/setter tanpa perlu mendefinisikan ulang.
 *   Hanya atribut eksklusif hotel (breakfastIncluded, breakfastFee) yang ditambahkan.
 *
 * [Polymorphism] calculateCost() di-override dengan logika kamar hotel:
 *   jumlah kamar dihitung dari jumlah orang (1 kamar per 2 orang),
 *   plus biaya sarapan jika tidak termasuk dalam harga kamar.
 *   Berbeda dari Hostel yang menghitung per tempat tidur.
 *
 * Rumus (spec BR-03):
 *   rooms    = ceil(people / 2)
 *   biaya    = pricePerNight × nights × rooms
 *   jika breakfastIncluded = false:
 *     biaya += breakfastFee × people × nights
 */
public class Hotel extends Accommodation {   // [Inheritance] extends Accommodation

    /** true jika sarapan sudah termasuk dalam harga kamar */
    private boolean breakfastIncluded;

    /** Biaya sarapan per orang per malam (hanya berlaku jika breakfastIncluded = false) */
    private double breakfastFee;

    /** Konstruktor default — dibutuhkan Gson */
    public Hotel() {}

    /**
     * [Inheritance] super() mengisi atribut warisan Accommodation.
     * Hotel hanya perlu menambahkan breakfastIncluded dan breakfastFee.
     */
    public Hotel(String id, String name, String city, double pricePerNight,
                 double rating, boolean breakfastIncluded, double breakfastFee) {
        super(id, name, city, pricePerNight, rating);   // [Inheritance]
        this.breakfastIncluded = breakfastIncluded;
        this.breakfastFee      = breakfastFee;
    }

    /**
     * [Polymorphism] Override calculateCost() dari Accommodation (abstract).
     *
     * Langkah:
     *  1. Hitung jumlah kamar: ceil(people / 2.0)  — 2 orang per kamar (BR-03)
     *  2. Biaya dasar       : pricePerNight × nights × rooms
     *  3. Jika sarapan tidak termasuk, tambahkan breakfastFee × people × nights
     *
     * Implementasi berbeda dari Hostel (per tempat tidur bukan per kamar),
     * membuktikan Polymorphism: List<Accommodation> berisi Hotel dan Hostel
     * dapat di-loop dan calculateCost() akan menghasilkan hasil yang benar
     * untuk masing-masing tipe tanpa if-else manual.
     */
    @Override
    public double calculateCost(int people, int nights) {
        // [BR-03] 1 kamar untuk setiap 2 orang, dibulatkan ke atas
        int rooms = (int) Math.ceil(people / 2.0);

        // Biaya kamar dasar
        double totalCost = getPricePerNight() * nights * rooms;

        // Tambahkan biaya sarapan jika tidak termasuk dalam harga kamar
        if (!breakfastIncluded) {
            totalCost += breakfastFee * people * nights;
        }

        return totalCost;
    }

    /**
     * [Polymorphism] Override getDescription() — menambahkan info sarapan.
     * [Inheritance] super.getDescription() dipanggil untuk memakai logika induk.
     */
    @Override
    public String getDescription() {
        String sarapan = breakfastIncluded ? "(Sarapan termasuk)" : "(Sarapan +Rp " + breakfastFee + "/org/mlm)";
        return "[Hotel] " + getName() + " – " + getCity() + " " + sarapan;
    }

    // --- Getter & Setter (Encapsulation) ---
    public boolean isBreakfastIncluded()                               { return breakfastIncluded; }
    public void    setBreakfastIncluded(boolean breakfastIncluded)     { this.breakfastIncluded = breakfastIncluded; }

    public double  getBreakfastFee()                                   { return breakfastFee; }
    public void    setBreakfastFee(double breakfastFee)                { this.breakfastFee = breakfastFee; }
}
