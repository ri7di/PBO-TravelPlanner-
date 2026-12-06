package travelplanner.exception;

/**
 * Custom checked exception saat tidak ditemukan alternatif rencana dalam anggaran (BR-08).
 * Menerapkan konsep PBO: Exception Handling (extends Exception).
 */
public class NoAlternativeFoundException extends Exception {

    public NoAlternativeFoundException(String message) {
        super(message);
    }

    public NoAlternativeFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
