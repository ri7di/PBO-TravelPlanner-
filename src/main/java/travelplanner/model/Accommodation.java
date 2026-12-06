package travelplanner.model;

import travelplanner.contract.Priceable;

/**
 * Kelas abstrak dasar untuk semua jenis akomodasi.
 *
 * [Abstraction] Accommodation tidak dapat diinstansiasi langsung.
 *   Mendefinisikan atribut umum (id, name, city, pricePerNight, rating)
 *   dan metode abstract calculateCost() yang wajib diimplementasikan subclass.
 *
 * [Inheritance] Hotel dan Hostel 'extends Accommodation':
 *   - Mewarisi semua atribut dan getter/setter tanpa menulis ulang.
 *   - Hanya perlu menambahkan atribut yang khas (kamar/sarapan untuk Hotel,
 *     bedPerRoom untuk Hostel).
 *
 * [Polymorphism] calculateCost() abstract di sini → di-override oleh:
 *   - Hotel  : menghitung per kamar, ceil(people/2)
 *   - Hostel : menghitung per tempat tidur, langsung × people
 *   AlternativeFinder dapat memproses List<Accommodation> berisi Hotel dan
 *   Hostel secara seragam — Java pilih implementasi yang benar saat runtime.
 *
 * [Realization] implements Priceable — memenuhi kontrak interface.
 */
public abstract class Accommodation implements Priceable {   // [Abstraction + Realization]

    // [Encapsulation] Atribut private; subclass mengakses via getPricePerNight(), dll.
    private String id;
    private String name;
    private String city;
    private double pricePerNight;   // harga per malam (makna berbeda di Hotel vs Hostel)
    private double rating;          // bintang / skor ulasan

    /** Konstruktor default — dibutuhkan Gson */
    public Accommodation() {}

    /**
     * [Inheritance] Dipanggil subclass via super(id, name, ...).
     * Memastikan atribut induk terisi tanpa kode duplikat di Hotel/Hostel.
     */
    public Accommodation(String id, String name, String city,
                         double pricePerNight, double rating) {
        this.id            = id;
        this.name          = name;
        this.city          = city;
        this.pricePerNight = pricePerNight;
        this.rating        = rating;
    }

    /**
     * [Abstraction + Polymorphism] Abstract — setiap subclass wajib override
     * dengan rumus biayanya masing-masing (kamar vs tempat tidur).
     *
     * @param people jumlah tamu
     * @param nights jumlah malam menginap
     * @return total biaya akomodasi
     */
    @Override
    public abstract double calculateCost(int people, int nights);

    /**
     * Deskripsi akomodasi. Dapat di-override subclass (Polymorphism).
     */
    public String getDescription() {
        return name + " – " + city + " (★ " + rating + ")";
    }

    // --- Getter & Setter (Encapsulation) ---
    public String getId()                                       { return id; }
    public void   setId(String id)                              { this.id = id; }

    public String getName()                                     { return name; }
    public void   setName(String name)                          { this.name = name; }

    public String getCity()                                     { return city; }
    public void   setCity(String city)                          { this.city = city; }

    public double getPricePerNight()                            { return pricePerNight; }
    public void   setPricePerNight(double pricePerNight)        { this.pricePerNight = pricePerNight; }

    public double getRating()                                   { return rating; }
    public void   setRating(double rating)                      { this.rating = rating; }
}
