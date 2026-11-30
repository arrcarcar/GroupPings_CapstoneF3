package Swing.FileHandling;

public class StorageException extends RuntimeException {
    /** Creates a file read or write error. */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
