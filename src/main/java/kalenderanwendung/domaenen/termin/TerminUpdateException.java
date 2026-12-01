package kalenderanwendung.domaenen.termin;

/**
 * Signalisiert, dass das Aktualisieren eines Termins fehlgeschlagen ist.
 * Die Änderungen wurden in diesem Fall zurückgerollt.
 */
public class TerminUpdateException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TerminUpdateException(String message, Throwable cause) {
        super(message, cause);
    }
}
