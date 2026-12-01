package kalenderanwendung.exceptions;

public class TerminUpdateException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TerminUpdateException(String message, Throwable cause) {
        super(message, cause);
    }
}
