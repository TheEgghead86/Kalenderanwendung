package kalenderanwendungtest;

import kalenderanwendung.appointment_management.Termin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests des aktuellen Datenobjekts, ohne zusätzliche Validierungsregeln. */
class TerminTest {
    private static final LocalDateTime BEGINN = LocalDateTime.of(2026, 11, 12, 10, 0);
    private static final LocalDateTime ENDE = BEGINN.plusHours(1);

    private Termin termin() {
        return new Termin("Besitzer", "Titel", BEGINN, ENDE, "Beschreibung", List.of("Anna"));
    }

    @Test
    void vollstaendigerKonstruktorUebernimmtAlleWerte() {
        Termin t = termin();
        assertAll(
                () -> assertEquals("Besitzer", t.getTerminOwner()),
                () -> assertEquals("Titel", t.getTitel()),
                () -> assertEquals(BEGINN, t.getBegin()),
                () -> assertEquals(ENDE, t.getEnd()),
                () -> assertEquals(BEGINN.toLocalDate(), t.getDate()),
                () -> assertEquals("Beschreibung", t.getNotiz()),
                () -> assertEquals(List.of("Anna"), t.getTeilnehmer()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-11-12T00:00", "2026-11-12T23:59", "2028-02-29T12:30"})
    void leitetDatumAusDemBeginnAb(String beginnText) {
        LocalDateTime beginn = LocalDateTime.parse(beginnText);
        Termin t = new Termin("Besitzer", "Titel", beginn, beginn.plusHours(2), "", List.of());
        assertEquals(beginn.toLocalDate(), t.getDate());
    }

    @Test
    void datumBleibtBeiTerminUeberMitternachtDasStartdatum() {
        LocalDateTime beginn = LocalDateTime.of(2026, 12, 31, 23, 30);
        Termin t = new Termin("Besitzer", "Titel", beginn, beginn.plusHours(2), "", List.of());
        assertEquals(LocalDate.of(2026, 12, 31), t.getDate());
        assertEquals(LocalDate.of(2027, 1, 1), t.getEnd().toLocalDate());
    }

    @Test
    void kopiertTeilnehmerlisteUnabhaengigVonDerEingabeliste() {
        List<String> original = new ArrayList<>(List.of("Anna", "Ben"));
        Termin t = new Termin("Besitzer", "Titel", BEGINN, ENDE, "", original);
        original.set(0, "Cem");
        original.add("Dora");
        original.remove("Ben");
        assertEquals(List.of("Anna", "Ben"), t.getTeilnehmer());
    }

    @Test
    void bleibtNachLeerenDerEingabelisteUnveraendert() {
        List<String> original = new ArrayList<>(List.of("Anna"));
        Termin t = new Termin("Besitzer", "Titel", BEGINN, ENDE, "", original);
        original.clear();
        assertEquals(List.of("Anna"), t.getTeilnehmer());
    }

    @Test
    void teilnehmerKoennenNichtEntferntWerden() {
        Termin t = termin();
        assertThrows(UnsupportedOperationException.class, () -> t.getTeilnehmer().remove(0));
        assertEquals(List.of("Anna"), t.getTeilnehmer());
    }

    @Test
    void teilnehmerlisteKannNichtGeleertWerden() {
        Termin t = termin();
        assertThrows(UnsupportedOperationException.class, () -> t.getTeilnehmer().clear());
        assertEquals(List.of("Anna"), t.getTeilnehmer());
    }

    @Test
    void lehntNullAlsTeilnehmerlisteAb() {
        assertThrows(NullPointerException.class,
                () -> new Termin("Besitzer", "Titel", BEGINN, ENDE, "", null));
    }

    @Test
    void lehntNullElementeInTeilnehmerlisteAb() {
        assertThrows(NullPointerException.class,
                () -> new Termin("Besitzer", "Titel", BEGINN, ENDE, "", Arrays.asList("Anna", null)));
    }

    @Test
    void akzeptiertLeereTeilnehmerliste() {
        Termin t = new Termin("Besitzer", "Titel", BEGINN, ENDE, "", List.of());
        assertNotNull(t.getTeilnehmer());
        assertTrue(t.getTeilnehmer().isEmpty());
    }

    @Test
    void erhaeltReihenfolgeUndDoppelteTeilnehmer() {
        Termin t = new Termin("Besitzer", "Titel", BEGINN, ENDE, "", List.of("Ben", "Anna", "Ben"));
        assertEquals(List.of("Ben", "Anna", "Ben"), t.getTeilnehmer());
    }

    @Test
    void generischerKonstruktorUnterstuetztAuchAndereTeilnehmertypen() {
        Termin t = new Termin("Besitzer", "Titel", BEGINN, ENDE, "", List.of(10, 20));
        assertEquals(List.of(10, 20), t.getTeilnehmer());
    }

    @Test
    void datumKonstruktorUebernimmtDatumTitelUndNotiz() {
        LocalDate datum = LocalDate.of(2028, 2, 29);
        Termin t = new Termin(datum, "Notiz", "Titel");
        assertAll(
                () -> assertEquals(datum, t.getDate()),
                () -> assertEquals("Titel", t.getTitel()),
                () -> assertEquals("Notiz", t.getNotiz()),
                () -> assertNull(t.getBegin()),
                () -> assertNull(t.getEnd()),
                () -> assertNull(t.getTerminOwner()),
                () -> assertTrue(t.getTeilnehmer().isEmpty()));
    }

    @Test
    void stringKonstruktorUebernimmtTitelUndNotizOhneDatumZuParsen() {
        Termin t = new Termin("Titel", "12.11.2026", "Notiz");
        assertAll(
                () -> assertEquals("Titel", t.getTitel()),
                () -> assertEquals("Notiz", t.getNotiz()),
                () -> assertNull(t.getDate()),
                () -> assertNull(t.getBegin()),
                () -> assertNull(t.getEnd()),
                () -> assertNull(t.getTerminOwner()),
                () -> assertTrue(t.getTeilnehmer().isEmpty()));
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {"Neuer Titel", "Änderung: Rücksprache", "  Titel  "})
    void titelSetterUebernimmtWertOhneNormalisierung(String titel) {
        Termin t = termin();
        t.setTitel(titel);
        assertEquals(titel, t.getTitel());
        assertEquals("Beschreibung", t.getNotiz());
        assertEquals(BEGINN, t.getBegin());
        assertEquals(List.of("Anna"), t.getTeilnehmer());
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {"Neue Notiz", "Zeile 1\nZeile 2", "  Notiz  "})
    void notizSetterUebernimmtWertOhneNormalisierung(String notiz) {
        Termin t = termin();
        t.setNotiz(notiz);
        assertEquals(notiz, t.getNotiz());
        assertEquals("Titel", t.getTitel());
        assertEquals(BEGINN, t.getBegin());
    }

    @Test
    void datumSetterVeraendertNichtBeginnUndEnde() {
        Termin t = termin();
        LocalDate neuesDatum = LocalDate.of(2027, 1, 1);
        t.setDate(neuesDatum);
        assertEquals(neuesDatum, t.getDate());
        assertEquals(BEGINN, t.getBegin());
        assertEquals(ENDE, t.getEnd());
    }

    @Test
    void datumSetterAkzeptiertNull() {
        Termin t = termin();
        t.setDate(null);
        assertNull(t.getDate());
        assertEquals(BEGINN, t.getBegin());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12.11.2026", "ungueltig"})
    void unformatierterDatumSetterVeraendertDasAuslesbareDatumNicht(String rohDatum) {
        // Es existiert kein Getter für dateUnformat. Geprüft wird nur das öffentliche Verhalten.
        Termin t = termin();
        t.setDateUnforma(rohDatum);
        assertEquals(BEGINN.toLocalDate(), t.getDate());
        assertEquals(BEGINN, t.getBegin());
    }

    @Test
    void nullBeginnFuehrtZuNullDatum() {
        Termin t = new Termin("Besitzer", "Titel", null, ENDE, "", List.of());
        assertNull(t.getBegin());
        assertNull(t.getDate());
        assertEquals(ENDE, t.getEnd());
    }

    @Test
    void konstruktorAkzeptiertNullEndeOhneEigeneZeitvalidierung() {
        Termin t = new Termin("Besitzer", "Titel", BEGINN, null, "", List.of());
        assertEquals(BEGINN, t.getBegin());
        assertNull(t.getEnd());
    }

    @ParameterizedTest
    @CsvSource({"0", "-1", "-60"})
    void datenobjektPrueftDieZeitreihenfolgeNicht(long minutenNachBeginn) {
        LocalDateTime ende = BEGINN.plusMinutes(minutenNachBeginn);
        Termin t = new Termin("Besitzer", "Titel", BEGINN, ende, "", List.of());
        assertEquals(BEGINN, t.getBegin());
        assertEquals(ende, t.getEnd());
    }

    @Test
    void aenderungEinesTerminsBeeinflusstKeinenAnderen() {
        Termin erster = termin();
        Termin zweiter = termin();
        erster.setTitel("Geändert");
        erster.setNotiz("Neue Notiz");
        erster.setDate(LocalDate.of(2027, 1, 1));
        assertEquals("Titel", zweiter.getTitel());
        assertEquals("Beschreibung", zweiter.getNotiz());
        assertEquals(BEGINN.toLocalDate(), zweiter.getDate());
    }

    @Test
    void setBeginSetztDasDatumNeuUndLaesstDenOwnerUnveraendert() {
        Termin t = termin();
        LocalDateTime neuerBeginn = LocalDateTime.of(2027, 3, 4, 8, 30);
        t.setBegin(neuerBeginn);
        assertAll(
                () -> assertEquals(neuerBeginn, t.getBegin()),
                () -> assertEquals(LocalDate.of(2027, 3, 4), t.getDate()),
                () -> assertEquals("Besitzer", t.getTerminOwner()));
    }

    @Test
    void setEndUndSetTeilnehmerUebernimmtNeueWerte() {
        Termin t = termin();
        LocalDateTime neuesEnde = LocalDateTime.of(2027, 3, 4, 9, 30);
        t.setEnd(neuesEnde);
        t.setTeilnehmer(List.of("Ben", "Cem"));
        assertAll(
                () -> assertEquals(neuesEnde, t.getEnd()),
                () -> assertEquals(List.of("Ben", "Cem"), t.getTeilnehmer()));
    }
}
