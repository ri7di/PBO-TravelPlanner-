package travelplanner.model;

import travelplanner.exception.BudgetExceededException;

/**
 * Mengelola anggaran dan pengeluaran untuk sebuah rencana perjalanan.
 * Menerapkan konsep PBO:
 *  - Composition        : Budget merupakan bagian utuh dari TripPlan.
 *  - Encapsulation      : atribut total dan spent private; spend() menjaga agar
 *                         spent tidak pernah melebihi total.
 *  - Exception Handling : melempar BudgetExceededException saat anggaran terlampaui (BR-05).
 */
public class Budget {

    private double total;
    private double spent;

    /** Konstruktor default untuk deserialisasi JSON (Gson) */
    public Budget() {}

    /** Konstruktor dengan validasi anggaran awal (BR-09: anggaran > 0) */
    public Budget(double total) {
        if (total <= 0) {
            throw new IllegalArgumentException("Anggaran total harus lebih dari 0.");
        }
        this.total = total;
        this.spent = 0;
    }

    /** Cek apakah anggaran masih mencukupi untuk pengeluaran sebesar amount */
    public boolean canAfford(double amount) {
        return amount >= 0 && (spent + amount) <= total;
    }

    /**
     * Mencatat pengeluaran baru (Encapsulation).
     * Melempar BudgetExceededException jika total pengeluaran melebihi anggaran total.
     */
    public void spend(double amount) throws BudgetExceededException {
        if (amount < 0) {
            throw new IllegalArgumentException("Jumlah pengeluaran tidak boleh negatif.");
        }
        if (!canAfford(amount)) {
            throw new BudgetExceededException(
                "Biaya melebihi anggaran! Sisa anggaran: Rp " + (long) getRemaining()
                + ", dibutuhkan: Rp " + (long) amount);
        }
        this.spent += amount;
    }

    /** Mengembalikan sisa anggaran yang masih tersedia */
    public double getRemaining() {
        return total - spent;
    }

    public double getTotal() { return total; }
    public void setTotal(double total) {
        if (total <= 0) {
            throw new IllegalArgumentException("Anggaran total harus lebih dari 0.");
        }
        this.total = total;
    }

    public double getSpent() { return spent; }
    public void setSpent(double spent) {
        if (spent < 0) {
            throw new IllegalArgumentException("Pengeluaran tidak boleh negatif.");
        }
        this.spent = spent;
    }
}
