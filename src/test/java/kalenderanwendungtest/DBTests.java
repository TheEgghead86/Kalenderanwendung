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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        assertNotNull(gespeichert.getId());
        entityManager.flush();
        entityManager.clear();
        return gespeichert.getId();
    }

    @Test
    void hinzufuegenSpeichertTerminInDerDatenbank() {
        Integer terminId = speichereTermin("DB-Termin");

        TerminEntity geladen = terminRepository.findById(terminId).orElseThrow();

        assertAll(
                () -> assertEquals("DB-Termin", geladen.getTitel()),
                () -> assertEquals("Notiz", geladen.getBeschreibung()),
                () -> assertEquals(BEGINN, geladen.getAnfang().toLocalDateTime()),
                () -> assertEquals(ENDE, geladen.getEnde().toLocalDateTime()),
                () -> assertEquals(kalender.getId(), geladen.getKalenderEntity().getId()));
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
        assertAll(
                () -> assertEquals("Geändert", geladen.getTitel()),
                () -> assertEquals("Neue Notiz", geladen.getBeschreibung()),
                () -> assertEquals(NEUER_BEGINN, geladen.getAnfang().toLocalDateTime()),
                () -> assertEquals(NEUES_ENDE, geladen.getEnde().toLocalDateTime()),
                () -> assertEquals(kalender.getId(), geladen.getKalenderEntity().getId()),
                () -> assertEquals(owner.getId(),
                        geladen.getKalenderEntity().getUserEntity().getId()),
                () -> assertEquals(1, geladen.getTeilnehmerListe().size()));
        TerminTeilnehmerEntity teilnahme = geladen.getTeilnehmerListe().get(0);
        assertEquals(teilnehmerName, teilnahme.getUserEntity().getVorname());
    }

    @Test
    void loeschenEntferntTerminAusDerDatenbank() {
        Integer terminId = speichereTermin("Zum Löschen");

        terminRepository.deleteById(terminId);
        entityManager.flush();
        entityManager.clear();

        assertTrue(terminRepository.findById(terminId).isEmpty());
    }
}
