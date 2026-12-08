package stocktrading;

/** Thrown when saved data cannot be written or read back. */
public class StorageException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** Creates the error with a message for the user. */
    public StorageException(String message) {
        super(message);
    }

    /** Creates the error with a message for the user and the underlying cause. */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
