package kalenderanwendungtest.termin;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.appointment_management.TerminCreation;
import kalenderanwendung.appointment_management.TerminEingabe;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;


/** Tests der öffentlichen Eingabeschnittstelle, ohne Spring oder Datenbank. */
@ResourceLock("SYSTEM_OUT")
@Timeout(5)
class TerminCreationTest {
    private static final String BEGINN = "12.11.2026 10:00";
    private static final String ENDE = "12.11.2026 11:00";

    private final TerminCreation creation = new TerminCreation();
    private PrintStream originalOut;
    private PrintStream testOut;
    private ByteArrayOutputStream ausgabe;

    @BeforeEach
    void leiteAusgabeUm() {
        originalOut = System.out;
        ausgabe = new ByteArrayOutputStream();
        testOut = new PrintStream(ausgabe, true, StandardCharsets.UTF_8);
        System.setOut(testOut);
    }

    @AfterEach
    void stelleAusgabeWiederHer() {
        System.setOut(originalOut);
        testOut.close();
    }

    private String eingabe(String... zeilen) {
        return String.join("\n", zeilen) + "\n";
    }

    private Termin erstellen(String... zeilen) {
        try (Scanner scanner = new Scanner(eingabe(zeilen))) {
            return creation.create(scanner, "owner@example.com");
        }
    }

    private String ausgabeText() {
        return ausgabe.toString(StandardCharsets.UTF_8);
    }

    private String morgenVormittag() {
        return TerminEingabe.FORMAT.format(LocalDate.now().plusDays(1).atTime(10, 0));
    }

    private String morgenAbend() {
        return TerminEingabe.FORMAT.format(LocalDate.now().plusDays(1).atTime(18, 0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Anna, Ben", ""})
    void fragtUnbekannteTeilnehmerErneutOhneAndereDatenZuVerlieren(String korrigiert) {
        try (Scanner scanner = new Scanner(eingabe("Besprechung", "n",
                "25.11.26 9", "10", "Raum 2", "Anna, Unbekannt",
                "Unbekannt", korrigiert, "MENUE"))) {
            Termin termin = creation.create(scanner, "Besitzer", teilnehmer -> {
                if (teilnehmer.contains("Unbekannt")) {
                    throw new IllegalArgumentException("Teilnehmer nicht gefunden.");
                }
            });

            Assertions.assertAll(
                    () -> Assertions.assertEquals("Besprechung", termin.getTitel()),
                    () -> Assertions.assertEquals("Raum 2", termin.getNotiz()),
                    () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 9, 0),
                            termin.getBegin()),
                    () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 10, 0),
                            termin.getEnd()),
                    () -> Assertions.assertEquals(TerminEingabe.teileTeilnehmer(korrigiert),
                            termin.getTeilnehmer()),
                    () -> Assertions.assertTrue(ausgabeText().contains(
                            "Bitte die Teilnehmer erneut eingeben.")),
                    () -> Assertions.assertEquals("MENUE", scanner.nextLine()));
        }
    }

    @Test
    void uebernimmtAlleEingegebenenDaten() {
        Termin termin = erstellen("Besprechung", "n", morgenVormittag(), morgenAbend(), "Raum 2", "Anna, Ben");

        Assertions.assertAll(
                () -> Assertions.assertEquals("Besprechung", termin.getTitel()),
                () -> Assertions.assertEquals("owner@example.com", termin.getTerminOwner()),
                () -> Assertions.assertEquals(0, termin.getBegin().getMinute()),
                () -> Assertions.assertEquals(0, termin.getBegin().getSecond()),
                () -> Assertions.assertTrue(termin.getBegin().isAfter(LocalDateTime.now())),
                () -> Assertions.assertEquals(TerminEingabe.parseEnde(morgenAbend()), termin.getEnd()),
                () -> Assertions.assertEquals("Raum 2", termin.getNotiz()),
                () -> Assertions.assertEquals(List.of("Anna", "Ben"), termin.getTeilnehmer()),
                () -> Assertions.assertFalse(termin.isGanztaegig()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "auto", "heute", "morgen", "25.11.26"})
    void verlangtEineUhrzeitBeimBeginn(String ohneUhrzeit) {
        Termin termin = erstellen("Titel", "n", ohneUhrzeit,
                "25.11.26 9", "10", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 9, 0),
                        termin.getBegin()),
                () -> Assertions.assertTrue(ausgabeText().contains(
                        "Für nicht ganztägige Termine ist eine Uhrzeit erforderlich.")));
    }

    @Test
    void akzeptiertFlexibleDatumsUndZeitformate() {
        Termin termin = erstellen("Titel", "n", "25.11.26 9", "26.11.26 10", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 9, 0),
                        termin.getBegin()),
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 26, 10, 0),
                        termin.getEnd()));
    }

    @Test
    void reineUhrzeitBeimEndeBeziehtSichAufDenBeginnTag() {
        Termin termin = erstellen("Titel", "n", "25.11.26 15", "16", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 15, 0),
                        termin.getBegin()),
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 16, 0),
                        termin.getEnd()));
    }

    @Test
    void reineUhrzeitBeimBeginnBeziehtSichAufHeute() {
        LocalDate heute = LocalDate.now();
        Termin termin = erstellen("Titel", "n", "9", "10", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(heute.atTime(9, 0), termin.getBegin()),
                () -> Assertions.assertEquals(heute.atTime(10, 0), termin.getEnd()));
    }

    @Test
    void akzeptiertSekundenUndEinzelneMinuten() {
        Termin termin = erstellen("Titel", "n",
                "25.11.26 9:5:7", "25.11.26 10:5:7", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 9, 5, 7),
                        termin.getBegin()),
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 10, 5, 7),
                        termin.getEnd()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "auto", "heute", "morgen", "26.11.26"})
    void verlangtEineUhrzeitBeimEnde(String ohneUhrzeit) {
        Termin termin = erstellen("Titel", "n", "25.11.26 9",
                ohneUhrzeit, "26.11.26 10", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 26, 10, 0),
                        termin.getEnd()),
                () -> Assertions.assertTrue(ausgabeText().contains(
                        "Für nicht ganztägige Termine ist eine Uhrzeit erforderlich.")));
    }

    @Test
    void fragtBeiUngueltigerReinerUhrzeitBeimBeginnErneut() {
        Termin termin = erstellen("Titel", "n", "24",
                "25.11.26 9", "26.11.26 10", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 9, 0),
                        termin.getBegin()),
                () -> Assertions.assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @Test
    void fragtBeiUngueltigemDatumMitUhrzeitBeimBeginnErneut() {
        Termin termin = erstellen("Titel", "n", "31.04.26 10:00",
                "25.11.26 9", "26.11.26 10", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 9, 0),
                        termin.getBegin()),
                () -> Assertions.assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @Test
    void fragtBeiEndeGleichBeginnErneut() {
        Termin termin = erstellen("Titel", "n", "25.11.26 10",
                "10", "25.11.26 11", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 11, 0),
                        termin.getEnd()),
                () -> Assertions.assertTrue(ausgabeText().contains(
                        "Das Ende muss nach dem Beginn liegen.")));
    }

    @Test
    void fragtBeiUngueltigerReinerUhrzeitBeimEndeErneut() {
        Termin termin = erstellen("Titel", "n", "25.11.26 9",
                "9:60", "10", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 10, 0),
                        termin.getEnd()),
                () -> Assertions.assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {" ", "\t", "\n", "\u2003"})
    void lehntFehlendenOderLeerenBesitzerVorDerEingabeAb(String owner) {
        try (Scanner scanner = new Scanner("unverbrauchte Eingabe\n")) {
            Assertions.assertThrows(IllegalArgumentException.class, () -> creation.create(scanner, owner));
            Assertions.assertEquals("unverbrauchte Eingabe", scanner.nextLine());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t", "\u2003"})
    void fragtNachLeeremTitelErneut(String ungueltig) {
        Termin termin = erstellen(ungueltig, "Gültiger Titel", "n", morgenVormittag(), morgenAbend(), "", "");
        Assertions.assertEquals("Gültiger Titel", termin.getTitel());
        Assertions.assertTrue(ausgabeText().contains("Die Eingabe darf nicht leer sein."));
    }

    @Test
    void entferntAeusserenWhitespaceUndErhaeltInnereLeerzeichen() {
        Termin termin = erstellen("\u2003 Team  Meeting \t", "n", morgenVormittag(), morgenAbend(),
                "  Notiz  mit Abstand  ", "  Anna , Ben  ");
        Assertions.assertAll(
                () -> Assertions.assertEquals("Team  Meeting", termin.getTitel()),
                () -> Assertions.assertEquals("Notiz  mit Abstand", termin.getNotiz()),
                () -> Assertions.assertEquals(List.of("Anna", "Ben"), termin.getTeilnehmer()));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "kein Datum", "2026-11-12 10:00", "12/11/2026 10:00",
            "31.04.2026 10:00", "29.02.2026 10:00",
            "00.11.2026 10:00", "12.00.2026 10:00", "12.13.2026 10:00",
            "12.11.2026 24", "12.11.2026 24:00", "12.11.2026 10:60",
            "12.11.2026 10:60:60"
    })
    void fragtNachUngueltigemEndeErneut(String ungueltig) {
        Termin termin = erstellen("Titel", "n", morgenVormittag(), ungueltig, morgenAbend(), "", "");
        Assertions.assertAll(
                () -> Assertions.assertEquals(TerminEingabe.parseEnde(morgenAbend()), termin.getEnd()),
                () -> Assertions.assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt.")));
    }

    @Test
    void akzeptiertExpliziteMitternacht() {
        Termin termin = erstellen("Titel", "n", "25.11.26 00:00", "01:00", "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 0, 0),
                        termin.getBegin()),
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 25, 1, 0),
                        termin.getEnd()));
    }

    @Test
    void fragtBeiEndeVorBeginnErneut() {
        String gestern = TerminEingabe.FORMAT.format(LocalDate.now().minusDays(1).atTime(10, 0));
        Termin termin = erstellen("Titel", "n", morgenVormittag(), gestern, morgenAbend(), "", "");

        Assertions.assertAll(
                () -> Assertions.assertEquals(TerminEingabe.parseEnde(morgenAbend()), termin.getEnd()),
                () -> Assertions.assertTrue(ausgabeText().contains("Das Ende muss nach dem Beginn liegen.")));
    }

    @Test
    void ganztaegigSetztBeginn0000UndEnde2359() {
        Termin termin = erstellen("Titel", "j", morgenVormittag(), "Heute", "", "");

        Assertions.assertAll(
                () -> Assertions.assertTrue(termin.isGanztaegig()),
                () -> Assertions.assertEquals(LocalDate.now().atStartOfDay(), termin.getBegin()),
                () -> Assertions.assertEquals(LocalDate.now().atTime(23, 59), termin.getEnd()));
    }

    @Test
    void ganztaegigUebernimmtBeiLeeremDatumDenBeginn() {
        Termin termin = erstellen("Titel", "j", "13.11.2026", "", "", "");

        Assertions.assertAll(
                () -> Assertions.assertTrue(termin.isGanztaegig()),
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 13, 0, 0), termin.getBegin()),
                () -> Assertions.assertEquals(LocalDateTime.of(2026, 11, 13, 23, 59), termin.getEnd()));
    }

    @Test
    void fragtNachUngueltigerGanztaegigAntwortErneut() {
        Termin termin = erstellen("Titel", "vielleicht", "j", morgenVormittag(), "Morgen", "", "");

        Assertions.assertAll(
                () -> Assertions.assertTrue(termin.isGanztaegig()),
                () -> Assertions.assertTrue(ausgabeText().contains("Bitte 'j' oder 'n' eingeben.")));
    }

    @Test
    void fragtNachUngueltigemGanztaegigDatumErneut() {
        Termin termin = erstellen("Titel", "j", morgenVormittag(), "ungueltig", "Morgen", "", "");

        Assertions.assertAll(
                () -> Assertions.assertTrue(termin.isGanztaegig()),
                () -> Assertions.assertEquals(LocalDate.now().plusDays(1).atStartOfDay(), termin.getBegin()),
                () -> Assertions.assertTrue(ausgabeText().contains("Ungültiges Datum.")));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5})
    void brichtBeiEingabeendeInJederEingabephaseAb(int vorhandeneZeilen) {
        String[] vollstaendig = {"Titel", "n", morgenVormittag(), morgenAbend(), "", ""};
        String input = vorhandeneZeilen == 0 ? ""
                : String.join("\n",
                        java.util.Arrays.copyOf(vollstaendig, vorhandeneZeilen)) + "\n";
        try (Scanner scanner = new Scanner(input)) {
            Assertions.assertThrows(IllegalStateException.class, () -> creation.create(scanner, "Besitzer"));
            Assertions.assertFalse(ausgabeText().contains("Terminobjekt wird erstellt:"));
        }
    }

    @Test
    void laesstScannerFuerDasMenueGeoeffnetUndVerbrauchtKeineWeitereZeile() {
        try (Scanner scanner = new Scanner(
                eingabe("Titel", "n", morgenVormittag(), morgenAbend(), "", "", "MENUE"))) {
            creation.create(scanner, "Besitzer");
            Assertions.assertEquals("MENUE", scanner.nextLine());
        }
    }

    @Test
    void kannMitDemselbenScannerMehrereTermineErstellen() {
        String input = eingabe("Erster", "n", morgenVormittag(), morgenAbend(), "Notiz 1", "Anna")
                + eingabe("Zweiter", "j", morgenVormittag(), "Morgen", "Notiz 2", "Ben");
        try (Scanner scanner = new Scanner(input)) {
            Termin erster = creation.create(scanner, "Owner 1");
            Termin zweiter = creation.create(scanner, "Owner 2");
            Assertions.assertAll(
                    () -> Assertions.assertEquals("Erster", erster.getTitel()),
                    () -> Assertions.assertFalse(erster.isGanztaegig()),
                    () -> Assertions.assertEquals("Zweiter", zweiter.getTitel()),
                    () -> Assertions.assertTrue(zweiter.isGanztaegig()),
                    () -> Assertions.assertEquals(List.of("Anna"), erster.getTeilnehmer()),
                    () -> Assertions.assertEquals(List.of("Ben"), zweiter.getTeilnehmer()));
        }
    }

    @Test
    void akzeptiertTitelErstNachMehrerenLeerenVersuchen() {
        Termin t = erstellen("", " ", "\t", "Titel", "n", BEGINN, ENDE, "", "");
        Assertions.assertEquals("Titel", t.getTitel());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "kein Datum", "2026-11-12 10:00", "12/11/2026 10:00",
            "31.04.2026 10:00",
            "29.02.2026 10:00", "00.11.2026 10:00", "12.00.2026 10:00",
            "12.13.2026 10:00", "12.11.2026 24:00", "12.11.2026 10:60"
    })
    void fragtNachUngueltigemBeginnErneut(String ungueltig) {
        Termin t = erstellen("Titel", "n", ungueltig, BEGINN, ENDE, "", "");
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 12, 10, 0), t.getBegin());
        Assertions.assertTrue(ausgabeText().contains("Ungültiger Zeitpunkt."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12.11.2026 10:00", "12.11.2026 09:59", "11.11.2026 23:59"})
    void fragtBeiEndeVorOderGleichBeginnErneut(String zuFrueh) {
        Termin t = erstellen("Titel", "n", BEGINN, zuFrueh, ENDE, "", "");
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 12, 11, 0), t.getEnd());
        Assertions.assertTrue(ausgabeText().contains("Das Ende muss nach dem Beginn liegen."));
    }

    @Test
    void verarbeitetGemischteFehleingabenBisZumGueltigenZeitraum() {
        Termin t = erstellen("Titel", "n", "falsch", "31.02.2026 10:00", BEGINN,
                "falsch", BEGINN, "12.11.2026 09:00", ENDE, "", "");
        Assertions.assertTrue(t.getEnd().isAfter(t.getBegin()));
        Assertions.assertEquals(LocalDateTime.of(2026, 11, 12, 11, 0), t.getEnd());
    }

    @ParameterizedTest
    @CsvSource({
            "28.02.2028 23:59,29.02.2028 00:00,2028-02-28T23:59,2028-02-29T00:00",
            "29.02.2028 10:00,29.02.2028 11:00,2028-02-29T10:00,2028-02-29T11:00",
            "31.12.2026 23:59,01.01.2027 00:00,2026-12-31T23:59,2027-01-01T00:00",
            "30.04.2026 23:59,01.05.2026 00:00,2026-04-30T23:59,2026-05-01T00:00",
            "12.11.2026 10:00,12.11.2026 10:01,2026-11-12T10:00,2026-11-12T10:01"
    })
    void akzeptiertGueltigeGrenzzeiten(String beginn, String ende, String erwartetBegin, String erwartetEnde) {
        Termin t = erstellen("Titel", "n", beginn, ende, "", "");
        Assertions.assertEquals(LocalDateTime.parse(erwartetBegin), t.getBegin());
        Assertions.assertEquals(LocalDateTime.parse(erwartetEnde), t.getEnd());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\u2003"})
    void erlaubtLeereBeschreibung(String beschreibung) {
        Assertions.assertEquals("", erstellen("Titel", "n", BEGINN, ENDE, beschreibung, "").getNotiz());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", ",", ",,,", " , , \t,"})
    void erzeugtBeiLeererTeilnehmereingabeEineLeereListe(String namen) {
        Assertions.assertTrue(erstellen("Titel", "n", BEGINN, ENDE, "", namen).getTeilnehmer().isEmpty());
    }

    @Test
    void entferntLeereTeilnehmerUndWhitespace() {
        Termin t = erstellen("Titel", "n", BEGINN, ENDE, "", ", Anna, , Ben ,\t, Cem,,");
        Assertions.assertEquals(List.of("Anna", "Ben", "Cem"), t.getTeilnehmer());
    }

    @Test
    void behaeltTeilnehmerreihenfolgeUndDoppelteNamenBei() {
        Termin t = erstellen("Titel", "n", BEGINN, ENDE, "", "Ben,Anna,Ben");
        Assertions.assertEquals(List.of("Ben", "Anna", "Ben"), t.getTeilnehmer());
    }

    @Test
    void uebernimmtUmlauteUndMehrteiligeNamen() {
        Termin t = erstellen("Ärztliche Rücksprache", "n", BEGINN, ENDE,
                "Grüße aus Köln", "Jörg Müller, Zoë Weiß");
        Assertions.assertEquals("Ärztliche Rücksprache", t.getTitel());
        Assertions.assertEquals("Grüße aus Köln", t.getNotiz());
        Assertions.assertEquals(List.of("Jörg Müller", "Zoë Weiß"), t.getTeilnehmer());
    }

    @Test
    void teilnehmerlisteIstUnveraenderbar() {
        Termin t = erstellen("Titel", "n", BEGINN, ENDE, "", "Anna");
        Assertions.assertThrows(UnsupportedOperationException.class, () -> t.getTeilnehmer().clear());
    }

    @ParameterizedTest
    @ValueSource(strings = {"\n", "Titel\nn\nfalsch\n", "Titel\nn\n12.11.2026 10:00\n12.11.2026 10:00\n"})
    void brichtAuchBeiEingabeendeNachFehleingabeAb(String input) {
        try (Scanner scanner = new Scanner(input)) {
            Assertions.assertThrows(IllegalStateException.class, () -> creation.create(scanner, "Besitzer"));
        }
    }
}
