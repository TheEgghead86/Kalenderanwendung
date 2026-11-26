package kalenderanwendungtest;

import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.ui.UserInterface;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ResourceLock("SYSTEM_OUT")
class UserInterfaceTest {
    private final TerminService terminService = mock(TerminService.class);
    private final UserInterface ui = new UserInterface(null, terminService, null);
    private final ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();
    private PrintStream originalOut;
    private PrintStream testOut;

    @BeforeEach
    void leiteAusgabeUm() {
        originalOut = System.out;
        testOut = new PrintStream(ausgabe, true, StandardCharsets.UTF_8);
        System.setOut(testOut);
    }

    @AfterEach
    void stelleAusgabeWiederHer() {
        System.setOut(originalOut);
        testOut.close();
    }

    private TerminEntity termin(String titel) {
        LocalDateTime beginn = LocalDateTime.of(2026, 11, 25, 9, 0);
        TerminEntity termin = new TerminEntity();
        termin.setTitel(titel);
        termin.setAnfang(Timestamp.valueOf(beginn));
        termin.setEnde(Timestamp.valueOf(beginn.plusHours(1)));
        return termin;
    }

    @Test
    void zeigtTermineDesBenutzersInServiceReihenfolge() {
        when(terminService.getTermineFuerBenutzer(10))
                .thenReturn(List.of(termin("Termin A"), termin("Termin B")));

        ui.zeigeTermineVonNutzerAn(10);

        String text = ausgabe.toString(StandardCharsets.UTF_8);
        Assertions.assertAll(
                () -> Assertions.assertTrue(text.contains("== Terminübersicht ==")),
                () -> Assertions.assertTrue(text.contains("[1] Termin A (Start: 2026-11-25 09:00:00.0)")),
                () -> Assertions.assertTrue(text.contains("[2] Termin B (Start: 2026-11-25 09:00:00.0)")),
                () -> Assertions.assertTrue(text.indexOf("Termin A") < text.indexOf("Termin B")));
        verify(terminService).getTermineFuerBenutzer(10);
    }

    @Test
    void zeigtHinweisBeiLeeremKalender() {
        when(terminService.getTermineFuerBenutzer(10)).thenReturn(List.of());

        ui.zeigeTermineVonNutzerAn(10);

        String text = ausgabe.toString(StandardCharsets.UTF_8);
        Assertions.assertTrue(text.contains("In deinem Kalender wurden keine Termine gefunden."));
        Assertions.assertFalse(text.contains("== Terminübersicht =="));
    }

    @Test
    void zeigtFehlerOhneAngemeldetenBenutzer() {
        ui.zeigeTermineVonNutzerAn(null);

        Assertions.assertTrue(ausgabe.toString(StandardCharsets.UTF_8)
                .contains("Fehler: Kein Benutzer angemeldet."));
        verifyNoInteractions(terminService);
    }
}
