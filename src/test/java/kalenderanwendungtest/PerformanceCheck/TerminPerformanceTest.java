
package kalenderanwendungtest.PerformanceCheck;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.termin.TerminService;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerService;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import({TerminService.class, TerminTeilnehmerService.class})
class TerminPerformanceTest {

    private static final int AUFWAERMDURCHLAEUFE = 10;
    private static final int MESSDURCHLAEUFE = 30;

    @Configuration
    @EnableJpaRepositories(
            basePackages = "kalenderanwendung.domaenen"
    )
    @EntityScan(
            basePackages = "kalenderanwendung.domaenen"
    )
    static class DatabaseTestConfiguration {
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KalenderRepository kalenderRepository;

    @Autowired
    private TerminService terminService;

    private Integer kalenderId;
    private UserEntity testUser;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString();

        testUser = new UserEntity();
        testUser.setVorname("PerformanceTest");
        testUser.setNachname("Benutzer");
        testUser.setEmail("performance-" + suffix + "@test.de");

        testUser = userRepository.save(testUser);

        KalenderEntity kalender = new KalenderEntity();
        kalender.setUserEntity(testUser);

        kalender = kalenderRepository.save(kalender);
        kalenderId = kalender.getId();
    }

    @AfterEach
    void tearDown() {
        if (testUser != null) {
            userRepository.delete(testUser);
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void messeSpeichernEinesTermins() {

        // Aufwärmphase
        for (int i = 0; i < AUFWAERMDURCHLAEUFE; i++) {
            terminService.speichereTermin(
                    kalenderId,
                    erstelleTermin("Warmup-" + i)
            );
        }

        // Eigentliche Messung
        List<Long> messwerte = new ArrayList<>();

        for (int i = 0; i < MESSDURCHLAEUFE; i++) {

            Termin termin = erstelleTermin("Messung-" + i);

            long start = System.nanoTime();

            TerminEntity gespeichert =
                    terminService.speichereTermin(kalenderId, termin);

            long ende = System.nanoTime();

            if (gespeichert.getId() == null) {
                throw new AssertionError(
                        "Der Termin wurde nicht gespeichert."
                );
            }

            messwerte.add(ende - start);
        }

        // Auswertung
        Collections.sort(messwerte);

        double durchschnitt =
                messwerte.stream()
                        .mapToLong(Long::longValue)
                        .average()
                        .orElse(0);

        double median =
                (messwerte.get(14) + messwerte.get(15)) / 2.0;

        long minimum = messwerte.get(0);
        long maximum = messwerte.get(messwerte.size() - 1);

        System.out.println("\n--- PERFORMANCE-MESSUNG ---");
        System.out.println("Aufwärmdurchläufe: " + AUFWAERMDURCHLAEUFE);
        System.out.println("Messdurchläufe: " + MESSDURCHLAEUFE);

        System.out.printf(Locale.ROOT,
                "Durchschnitt: %.3f ms%n",
                durchschnitt / 1_000_000.0);

        System.out.printf(Locale.ROOT,
                "Median: %.3f ms%n",
                median / 1_000_000.0);

        System.out.printf(Locale.ROOT,
                "Minimum: %.3f ms%n",
                minimum / 1_000_000.0);

        System.out.printf(Locale.ROOT,
                "Maximum: %.3f ms%n",
                maximum / 1_000_000.0);

        System.out.println("---------------------------\n");
    }

    private Termin erstelleTermin(String titel) {
        LocalDateTime beginn =
                LocalDateTime.now().plusDays(1);

        return new Termin(
                "PerformanceTest",
                titel + "-" + UUID.randomUUID(),
                beginn,
                beginn.plusHours(1),
                "Automatisch erzeugter Performance-Test",
                List.of()
        );
    }
}
