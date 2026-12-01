package kalenderanwendungtest.termin;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.termin.TerminCleanUpService;
import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.termin.TerminRepository;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerService;
import kalenderanwendung.domaenen.user.UserRepository;
import kalenderanwendung.domaenen.user.UserService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({UserService.class, TerminService.class, TerminCleanUpService.class, TerminTeilnehmerService.class})
public class TerminDeletionTest {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private TerminRepository terminRepository;

    @Autowired
    private KalenderRepository kalenderRepository;

    @Autowired
    private UserService userService;

    @Autowired
    TerminService terminService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TerminCleanUpService terminCleanUpService;

    @BeforeEach
    public void setup() {
        if (!userService.checkIfUserExists("DasIstEineMail@mail.com")) {
            userService.erstelleUserMitKalender("Nujabes",
                    "Yamada",
                    "DasIstEineMail@mail.com");
        }
        if (!userService.checkIfUserExists("anna@test.com")) {
            userService.erstelleUserMitKalender("Anna",
                    "Tester",
                    "anna@test.com");
        }
    }

    @Configuration
    @EnableJpaRepositories(basePackages = "kalenderanwendung.domaenen")
    @EntityScan(basePackages = "kalenderanwendung.domaenen")
    static class DatabaseTestConfiguration {
    }

    @Test
    void testTerminHistorisierenSoftDelete() {
        List<String> teilnehmer = List.of("Anna");

        Integer benutzerId = userRepository
                .getByEmailIgnoreCase("DasIstEineMail@mail.com")
                .getId();

        Integer kalenderId = kalenderRepository.findKalenderByUserId(benutzerId)
                .orElseThrow()
                .getId();

        Termin termin = new Termin(
                "DasIstEineMail@mail.com",
                "Zahnarzttermin",
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(1),
                "Beschreibung",
                teilnehmer
        );

        TerminEntity savedTermin = terminService.speichereTermin(kalenderId, termin);
        int terminId = savedTermin.getId();

        Assertions.assertThat(savedTermin.isIstGeloescht()).isFalse();

        terminService.historisiereTermin(terminId);

        terminRepository.flush();

        TerminEntity geloeschterTermin = terminRepository.findById(terminId).orElseThrow();

        Assertions.assertThat(geloeschterTermin.isIstGeloescht()).isTrue();
    }

    @Test
    void testLoescheHistorisiertenTermin() {
        List<String> teilnehmer = List.of("Anna");

        Termin termin = new Termin(
                "DasIstEineMail@mail.com",
                "HistorisierterTermin",
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(1),
                "Beschreibung",
                teilnehmer
        );

        TerminEntity savedTermin = terminService.speichereTermin(
                kalenderRepository.findKalenderByUserId(
                        userRepository.getByEmailIgnoreCase("DasIstEineMail@mail.com").getId()
                ).orElseThrow().getId(),
                termin
        );
        int terminId = savedTermin.getId();

        String terminTitel = savedTermin.getTitel();
        logger.info("Test-Termin '{}' (ID: {}) erfolgreich erstellt.", terminTitel, terminId);

        terminService.historisiereTermin(terminId);
        logger.info("Termin mit ID {} wurde als Soft-Delete markiert.", terminId);

        TerminEntity geloeschterTermin = terminRepository.findById(terminId).orElseThrow();
        geloeschterTermin.setIstGeloeschtAm(Timestamp.valueOf(LocalDate.now().minusDays(31).atStartOfDay()));
        terminRepository.save(geloeschterTermin);
        terminRepository.flush();

        logger.info("Löschdatum für Termin ID {} wurde künstlich auf vor 31 Tage gesetzt.", terminId);

        logger.info("Starte Termin-Cleanup (Hard-Delete für Termine > 30 Tage)...");
        terminCleanUpService.cleanupDeletedAppointments();

        boolean existiertNoch = terminRepository.existsById(terminId);
        logger.info("Cleanup abgeschlossen. Existiert Termin ID {} noch in der Datenbank? -> {}", terminId, existiertNoch);

        Assertions.assertThat(existiertNoch).isFalse();
    }
}