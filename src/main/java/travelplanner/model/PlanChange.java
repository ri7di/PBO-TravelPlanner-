package travelplanner.model;

import java.time.LocalDateTime;

/**
 * Merepresentasikan perubahan harga atau jadwal yang memicu peninjauan ulang (BR-07).
 * Menerapkan konsep PBO:
 *  - Encapsulation : atribut private diakses melalui getter/setter.
 *  - Constructor   : overloading konstruktor sesuai jenis perubahan (harga vs jadwal).
 */
public class PlanChange {

    private ChangeType type;
    private String target;              // id transportasi atau akomodasi
    private double newPrice;
    private LocalDateTime newDeparture;

    /** Konstruktor default untuk deserialisasi JSON (Gson) */
    public PlanChange() {}

    /** Konstruktor perubahan harga (HARGA_NAIK) */
    public PlanChange(ChangeType type, String target, double newPrice) {
        if (type == null) {
            throw new IllegalArgumentException("Jenis perubahan tidak boleh null.");
        }
        if (target == null || target.isBlank()) {
            throw new IllegalArgumentException("Target perubahan tidak boleh kosong.");
        }
        if (newPrice < 0) {
            throw new IllegalArgumentException("Harga baru tidak boleh negatif.");
        }
        this.type = type;
        this.target = target;
        this.newPrice = newPrice;
    }

    /** Konstruktor perubahan jadwal keberangkatan (JADWAL_BERUBAH) */
    public PlanChange(ChangeType type, String target, LocalDateTime newDeparture) {
        if (type == null) {
            throw new IllegalArgumentException("Jenis perubahan tidak boleh null.");
        }
        if (target == null || target.isBlank()) {
            throw new IllegalArgumentException("Target perubahan tidak boleh kosong.");
        }
        if (newDeparture == null) {
            throw new IllegalArgumentException("Jadwal baru tidak boleh null.");
        }
        this.type = type;
        this.target = target;
        this.newDeparture = newDeparture;
    }

    public ChangeType getType() { return type; }
    public void setType(ChangeType type) { this.type = type; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public double getNewPrice() { return newPrice; }
    public void setNewPrice(double newPrice) { this.newPrice = newPrice; }

    public LocalDateTime getNewDeparture() { return newDeparture; }
    public void setNewDeparture(LocalDateTime newDeparture) { this.newDeparture = newDeparture; }
}
