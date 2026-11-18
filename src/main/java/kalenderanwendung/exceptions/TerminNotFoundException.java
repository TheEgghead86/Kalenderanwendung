package kalenderanwendung.exceptions;

public class TerminNotFoundException extends RuntimeException {
    public TerminNotFoundException(String message) {
        super(message);
    }
}
