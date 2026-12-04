/**
 * Custom exception untuk kesalahan validasi / format data.
 */
public class DataException extends Exception {
    public DataException(String message) {
        super(message);
    }
}
