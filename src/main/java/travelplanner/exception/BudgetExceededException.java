package travelplanner.exception;

/**
 * Custom checked exception saat total biaya melebihi anggaran (BR-05).
 * Menerapkan konsep PBO: Exception Handling (extends Exception).
 */
public class BudgetExceededException extends Exception {

    public BudgetExceededException(String message) {
        super(message);
    }

    public BudgetExceededException(String message, Throwable cause) {
        super(message, cause);
    }
}
