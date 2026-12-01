package kalenderanwendungtest;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.termin.TerminRepository;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerEntity;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerService;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import kalenderanwendung.exceptions.TerminUpdateException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.transaction.TestTransaction;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;


/**
 * Datenbanktests für Hinzufügen, Ändern und Löschen von Terminen.
 * Sie laufen gegen die in application.properties konfigurierte PostgreSQL-Datenbank.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TerminService.class, TerminTeilnehmerService.class})
class DBTests {

    private static final LocalDateTime BEGINN =
            LocalDateTime.of(2026, 11, 12, 10, 0);
    private static final LocalDateTime ENDE = BEGINN.plusHours(1);
    private static final LocalDateTime NEUER_BEGINN =
            LocalDateTime.of(2026, 11, 13, 12, 0);
    private static final LocalDateTime NEUES_ENDE =
            LocalDateTime.of(2026, 11, 13, 13, 0);

    @Configuration
    @EnableJpaRepositories(basePackages = "kalenderanwendung.domaenen")
    @EntityScan(basePackages = "kalenderanwendung.domaenen")
    static class DatabaseTestConfiguration {
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private KalenderRepository kalenderRepository;
    @Autowired
    private TerminRepository terminRepository;
    @Autowired
    private TerminService terminService;
    @Autowired
    private TestEntityManager entityManager;

    private UserEntity owner;
    private KalenderEntity kalender;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        owner = speichereUser("Owner-" + suffix);
        kalender = new KalenderEntity();
        kalender.setUserEntity(owner);
        kalender = kalenderRepository.save(kalender);
    }

    private UserEntity speichereUser(String vorname) {
        UserEntity user = new UserEntity();
        user.setVorname(vorname);
        user.setNachname("DBTester");
        user.setEmail(vorname + "@dbtest.example.com");
        return userRepository.save(user);
    }

    private Integer speichereTermin(String titel) {
        Termin termin = new Termin(owner.getVorname(), titel,
                BEGINN, ENDE, "Notiz", List.of());
        TerminEntity gespeichert = terminService.speichereTermin(kalender.getId(), termin);
        Assertions.assertNotNull(gespeichert.getId());
        entityManager.flush();
        entityManager.clear();
        return gespeichert.getId();
    }

    @Test
    void emailSucheIgnoriertGrossUndKleinschreibung() {
        entityManager.flush();
        entityManager.clear();

        String kleingeschrieben = owner.getEmail().toLowerCase(Locale.ROOT);
        String grossgeschrieben = owner.getEmail().toUpperCase(Locale.ROOT);

        for (String email : List.of(owner.getEmail(), kleingeschrieben, grossgeschrieben)) {
            Assertions.assertAll(
                    () -> Assertions.assertTrue(userRepository.existsByEmailIgnoreCase(email)),
                    () -> Assertions.assertEquals(owner.getId(),
                            userRepository.findByEmailIgnoreCase(email).getId()),
                    () -> Assertions.assertEquals(owner.getId(),
                            userRepository.getByEmailIgnoreCase(email).getId()));
        }
    }

    @Test
    void eigeneTeilnahmeEntfernenEntferntNurDenKalendereintragDesGastes() {
        UserEntity gast = speichereUser("Gast-" + UUID.randomUUID());
        UserEntity andererGast = speichereUser("AndererGast-" + UUID.randomUUID());
        Termin termin = new Termin(owner.getVorname(), "Einladung",
                BEGINN, ENDE, "", List.of(gast.getVorname(), andererGast.getVorname()));
        Integer terminId = terminService.speichereTermin(kalender.getId(), termin).getId();
        entityManager.flush();
        entityManager.clear();

        terminService.entferneEigeneTeilnahme(gast.getId(), terminId);
        entityManager.clear();

        Assertions.assertAll(
                () -> Assertions.assertTrue(terminService.findeKalenderTermine(gast.getId()).isEmpty()),
                () -> Assertions.assertEquals(1, terminService.findeKalenderTermine(owner.getId()).size()),
                () -> Assertions.assertEquals(1, terminService.findeKalenderTermine(andererGast.getId()).size()),
                () -> Assertions.assertTrue(terminRepository.existsById(terminId)));
    }

    @Test
    void teilnehmerSiehtTerminImEigenenKalenderUndNachEntfernungNichtMehr() {
        UserEntity teilnehmer = speichereUser("Gast-" + UUID.randomUUID());
        UserEntity unbeteiligt = speichereUser("Unbeteiligt-" + UUID.randomUUID());
        Termin termin = new Termin(owner.getVorname(), "Gemeinsamer Termin",
                BEGINN, ENDE, "", List.of(teilnehmer.getVorname()));
        Integer terminId = terminService.speichereTermin(kalender.getId(), termin).getId();
        entityManager.flush();
        entityManager.clear();

        Assertions.assertAll(
                () -> Assertions.assertEquals(List.of(terminId), terminService
                        .findeKalenderTermine(owner.getId()).stream().map(Termin::getId).toList()),
                () -> Assertions.assertEquals(List.of(terminId), terminService
                        .findeKalenderTermine(teilnehmer.getId()).stream().map(Termin::getId).toList()),
                () -> Assertions.assertTrue(terminService
                        .findeKalenderTermine(unbeteiligt.getId()).isEmpty()));

        Termin ohneTeilnehmer = new Termin(owner.getVorname(), "Gemeinsamer Termin",
                BEGINN, ENDE, "", List.of());
        terminService.aendereTermin(owner.getId(), terminId, ohneTeilnehmer);
        entityManager.flush();
        entityManager.clear();

        Assertions.assertTrue(terminService.findeKalenderTermine(teilnehmer.getId()).isEmpty());
        Assertions.assertEquals(1, terminService.findeKalenderTermine(owner.getId()).size());
    }

    @Test
    void hinzufuegenSpeichertVorhandeneTeilnehmerInDerDatenbank() {
        UserEntity teilnehmer = speichereUser("Teilnehmer-" + UUID.randomUUID());
        Termin termin = new Termin(owner.getVorname(), "Mit Teilnehmer",
                BEGINN, ENDE, "", List.of(teilnehmer.getVorname()));

        Integer terminId = terminService.speichereTermin(kalender.getId(), termin).getId();
        entityManager.flush();
        entityManager.clear();

        TerminEntity geladen = terminRepository.findById(terminId).orElseThrow();
        Assertions.assertEquals(1, geladen.getTeilnehmerListe().size());
        Assertions.assertEquals(teilnehmer.getId(),
                geladen.getTeilnehmerListe().get(0).getUserEntity().getId());
    }

    @Test
    void hinzufuegenSpeichertTerminInDerDatenbank() {
        Integer terminId = speichereTermin("DB-Termin");

        TerminEntity geladen = terminRepository.findById(terminId).orElseThrow();

        Assertions.assertAll(
                () -> Assertions.assertEquals("DB-Termin", geladen.getTitel()),
                () -> Assertions.assertEquals("Notiz", geladen.getBeschreibung()),
                () -> Assertions.assertEquals(BEGINN, geladen.getAnfang().toLocalDateTime()),
                () -> Assertions.assertEquals(ENDE, geladen.getEnde().toLocalDateTime()),
                () -> Assertions.assertEquals(kalender.getId(), geladen.getKalenderEntity().getId()));
    }

    @Test
    void updatenAendertTerminUndTeilnehmerInDerDatenbank() {
        Integer terminId = speichereTermin("Ursprung");
        String teilnehmerName = "Teilnehmer-" + UUID.randomUUID().toString().substring(0, 8);
        speichereUser(teilnehmerName);
        entityManager.flush();
        entityManager.clear();

        Termin aenderung = new Termin("Ein anderer Owner", "Geändert",
                NEUER_BEGINN, NEUES_ENDE, "Neue Notiz", List.of(teilnehmerName));
        terminService.aendereTermin(owner.getId(), terminId, aenderung);
        entityManager.flush();
        entityManager.clear();

        TerminEntity geladen = terminRepository.findById(terminId).orElseThrow();
        Assertions.assertAll(
                () -> Assertions.assertEquals("Geändert", geladen.getTitel()),
                () -> Assertions.assertEquals("Neue Notiz", geladen.getBeschreibung()),
                () -> Assertions.assertEquals(NEUER_BEGINN, geladen.getAnfang().toLocalDateTime()),
                () -> Assertions.assertEquals(NEUES_ENDE, geladen.getEnde().toLocalDateTime()),
                () -> Assertions.assertEquals(kalender.getId(), geladen.getKalenderEntity().getId()),
                () -> Assertions.assertEquals(owner.getId(),
                        geladen.getKalenderEntity().getUserEntity().getId()),
                () -> Assertions.assertEquals(1, geladen.getTeilnehmerListe().size()));
        TerminTeilnehmerEntity teilnahme = geladen.getTeilnehmerListe().get(0);
        Assertions.assertEquals(teilnehmerName, teilnahme.getUserEntity().getVorname());
    }

    @Test
    void loeschenEntferntTerminAusDerDatenbank() {
        Integer terminId = speichereTermin("Zum Löschen");

        terminRepository.deleteById(terminId);
        entityManager.flush();
        entityManager.clear();

        Assertions.assertTrue(terminRepository.findById(terminId).isEmpty());
    }



    @Test
    void aenderungBeiDatenbankfehlerRolltTerminUndTeilnehmerZurueck() {

        // Ausgangsdaten aus @BeforeEach sichern
        entityManager.flush();

        TestTransaction.flagForCommit();
        TestTransaction.end();

        // Ab hier keine Testtransaktion mehr verwenden!

        // Arrange: Zwei Teilnehmer anlegen
        UserEntity alterTeilnehmer =
                speichereUser("AlterTeilnehmer-" + UUID.randomUUID());

        UserEntity neuerTeilnehmer =
                speichereUser("NeuerTeilnehmer-" + UUID.randomUUID());

        // Termin mit ursprünglichem Teilnehmer erstellen
        Termin ursprungsTermin = new Termin(
                owner.getVorname(),
                "Ursprünglicher Termin",
                BEGINN,
                ENDE,
                "Ursprüngliche Beschreibung",
                List.of(alterTeilnehmer.getVorname())
        );

        Integer terminId = terminService
                .speichereTermin(kalender.getId(), ursprungsTermin)
                .getId();

        // WICHTIG:
        // Kein entityManager.flush() oder clear() mehr!
        // speichereTermin() hat seine eigene Transaktion
        // und beim Methodenende wird committed.

        // Datenbankfehler gezielt provozieren
        jdbcTemplate.execute("""
            ALTER TABLE termin
            ADD CONSTRAINT chk_test_rollback_titel
            CHECK (titel <> 'ROLLBACK_TEST_TRIGGER')
            """);

        try {
            // Act: Termin und Teilnehmer ändern
            Termin aenderung = new Termin(
                    owner.getVorname(),
                    "ROLLBACK_TEST_TRIGGER",
                    NEUER_BEGINN,
                    NEUES_ENDE,
                    "Neue Beschreibung",
                    List.of(neuerTeilnehmer.getVorname())
            );

            Assertions.assertThrows(
                    TerminUpdateException.class,
                    () -> terminService.aendereTermin(
                            owner.getId(),
                            terminId,
                            aenderung
                    )
            );

            // Assert: Tatsächlichen Datenbankbestand prüfen
            String gespeicherterTitel = jdbcTemplate.queryForObject(
                    "SELECT titel FROM termin WHERE id = ?",
                    String.class,
                    terminId
            );

            List<Integer> gespeicherteTeilnehmer =
                    jdbcTemplate.queryForList(
                            "SELECT user_id FROM termin_teilnehmer WHERE termin_id = ?",
                            Integer.class,
                            terminId
                    );

            Assertions.assertAll(
                    () -> Assertions.assertEquals(
                            "Ursprünglicher Termin",
                            gespeicherterTitel
                    ),
                    () -> Assertions.assertEquals(
                            List.of(alterTeilnehmer.getId()),
                            gespeicherteTeilnehmer
                    )
            );

        } finally {
            jdbcTemplate.execute("""
                ALTER TABLE termin
                DROP CONSTRAINT IF EXISTS chk_test_rollback_titel
                """);
        }
    }


}
