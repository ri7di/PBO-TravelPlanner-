package travelplanner.exception;

/**
 * Exception runtime yang membungkus SQLException atau kegagalan akses data (repository).
 * Menerapkan konsep PBO: Exception Handling & Abstraction (lapisan bisnis/UI tidak
 * terikat langsung pada detail SQLException dari JDBC).
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
