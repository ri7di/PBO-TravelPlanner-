package travelplanner.model;

import java.time.LocalDateTime;

/**
 * Transportasi jenis bus.
 *
 * [Inheritance] Bus mewarisi Transportation — id, name, origin, destination,
 *   basePrice, departure, getDescription(), dan semua getter/setter tersedia
 *   tanpa ditulis ulang.
 *
 * [Polymorphism] calculateCost() di-override dengan rumus bus:
 *   ada faktor diskon 0.9 (10% untuk grup) yang membedakannya dari Train dan Flight.
 *   Service dapat memanggil calculateCost() pada List<Transportation> berisi
 *   Flight, Train, Bus secara seragam — Java memilih implementasi yang tepat
 *   saat runtime (dynamic dispatch).
 *
 * Rumus (spec BR-02):
 *   biaya = basePrice × people × 0.9   (diskon grup)
 */
public class Bus extends Transportation {   // [Inheritance] extends Transportation

    /** Nama perusahaan bus / operator. Atribut tambahan khusus Bus. */
    private String operatorName;

    /** Konstanta diskon grup — lebih mudah diubah jika kebijakan berubah */
    private static final double GROUP_DISCOUNT = 0.9;

    /** Konstruktor default — dibutuhkan Gson */
    public Bus() {}

    /**
     * [Inheritance] super() mengisi atribut warisan Transportation.
     * Bus hanya perlu menambahkan operatorName.
     */
    public Bus(String id, String name, String origin, String destination,
               double basePrice, LocalDateTime departure, String operatorName) {
        super(id, name, origin, destination, basePrice, departure); // [Inheritance]
        this.operatorName = operatorName;
    }

    /**
     * [Polymorphism] Override calculateCost() dengan rumus bus berDiskon:
     * basePrice × people × GROUP_DISCOUNT (0.9).
     * Diskon 10% berlaku karena bus diasumsikan untuk perjalanan grup.
     * Implementasi ini berbeda dari Flight (ada baggageFee) dan Train (tidak ada diskon),
     * membuktikan Polymorphism: satu antarmuka, banyak bentuk perilaku.
     */
    @Override
    public double calculateCost(int people, int nights) {
        // Rumus spec: basePrice × people × 0.9
        return getBasePrice() * people * GROUP_DISCOUNT;
    }

    /**
     * [Polymorphism] Override getDescription() — menambahkan nama operator bus.
     * [Inheritance] super.getDescription() dipanggil untuk memakai logika induk.
     */
    @Override
    public String getDescription() {
        return "[Bus] " + operatorName + " – " + super.getDescription(); // [Inheritance]
    }

    // --- Getter & Setter (Encapsulation) ---
    public String getOperatorName()                      { return operatorName; }
    public void   setOperatorName(String operatorName)   { this.operatorName = operatorName; }
}
