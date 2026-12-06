package travelplanner.exception;

/**
 * Custom checked exception saat input pembuatan rencana tidak valid (BR-09).
 * Contoh: jumlah malam ≤ 0, jumlah orang ≤ 0, atau anggaran ≤ 0.
 * Menerapkan konsep PBO: Exception Handling (extends Exception).
 */
public class InvalidPlanException extends Exception {

    public InvalidPlanException(String message) {
        super(message);
    }

    public InvalidPlanException(String message, Throwable cause) {
        super(message, cause);
    }
}
