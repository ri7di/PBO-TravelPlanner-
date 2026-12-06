package travelplanner.model;

import java.time.LocalDateTime;

/**
 * Transportasi jenis pesawat terbang.
 *
 * [Inheritance] Flight mewarisi seluruh atribut dan method dari Transportation
 *   (id, name, origin, destination, basePrice, departure, getDescription, getter/setter).
 *   Dengan 'extends Transportation', kita tidak perlu mendefinisikan ulang atribut tersebut.
 *
 * [Polymorphism] calculateCost() di-override: setiap subclass Transportation
 *   punya perilaku hitung biaya yang berbeda-beda meski dipanggil lewat
 *   referensi bertipe Transportation (Runtime Polymorphism / dynamic dispatch).
 *
 * Rumus (spec BR-02):
 *   biaya = (basePrice + baggageFee) × people
 *   (pulang-pergi dikali 2 oleh CostCalculator, bukan di sini)
 */
public class Flight extends Transportation {   // [Inheritance] extends Transportation

    // Atribut tambahan khusus pesawat — tidak ada di kelas induk
    private String airline;
    private double baggageFee;   // biaya bagasi per orang

    /** Konstruktor default — dibutuhkan Gson untuk deserialisasi JSON */
    public Flight() {}

    /**
     * Konstruktor lengkap.
     * super() memanggil konstruktor Transportation untuk mengisi atribut warisan.
     * [Inheritance] Kita tidak perlu menyalin kode inisialisasi id, name, dll.
     */
    public Flight(String id, String name, String origin, String destination,
                  double basePrice, LocalDateTime departure,
                  String airline, double baggageFee) {
        // [Inheritance] delegasikan inisialisasi atribut induk ke super()
        super(id, name, origin, destination, basePrice, departure);
        this.airline    = airline;
        this.baggageFee = baggageFee;
    }

    /**
     * [Polymorphism] Override calculateCost() dari Transportation (abstract).
     * Rumus: (basePrice + baggageFee) × people  — spec BR-02 baris pesawat.
     * baggageFee selalu dihitung per orang karena setiap penumpang punya bagasi.
     */
    @Override
    public double calculateCost(int people, int nights) {
        return (getBasePrice() + baggageFee) * people;
    }

    /**
     * [Polymorphism] Override getDescription() dari Transportation.
     * super.getDescription() memanggil implementasi induk lalu ditambah info maskapai.
     */
    @Override
    public String getDescription() {
        // [Inheritance] memanfaatkan kembali logika getDescription() milik induk
        return "[Pesawat] " + airline + " – " + super.getDescription();
    }

    // --- Getter & Setter (Encapsulation) ---
    public String getAirline()                        { return airline; }
    public void   setAirline(String airline)          { this.airline = airline; }

    public double getBaggageFee()                     { return baggageFee; }
    public void   setBaggageFee(double baggageFee)    { this.baggageFee = baggageFee; }
}
