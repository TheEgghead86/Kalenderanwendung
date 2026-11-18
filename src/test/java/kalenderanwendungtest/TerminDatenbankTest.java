package kalenderanwendungtest;

import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.termin.TerminRepository;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import jakarta.persistence.EntityManager;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TerminDatenbankTest {

    private static final Logger logger = LoggerFactory.getLogger(TerminDatenbankTest.class);

    @Configuration
    @EnableJpaRepositories(basePackages = "kalenderanwendung.domaenen")
    @EntityScan(basePackages = "kalenderanwendung.domaenen")
    static class DatabaseTestConfiguration {
    }

    @Autowired
    private TerminRepository terminRepository;

    @Autowired
    private KalenderRepository kalenderRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void erstelltGibtAusUndLoeschtTermin() {
        String titel;
        do {
            titel = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        } while (terminRepository.findByTitel(titel) != null);

        KalenderEntity kalender = kalenderRepository.saveAndFlush(new KalenderEntity());
        LocalDateTime beginn = LocalDateTime.of(2026, 11, 18, 10, 0);

        TerminEntity neuerTermin = new TerminEntity();
        neuerTermin.setKalenderEntity(kalender);
        neuerTermin.setTitel(titel);
        neuerTermin.setBeschreibung("Datenbanktesttermin");
        neuerTermin.setAnfang(Timestamp.valueOf(beginn));
        neuerTermin.setEnde(Timestamp.valueOf(beginn.plusHours(1)));
        neuerTermin.setIstGanztaegig(false);
        neuerTermin.setTeilnehmerListe(List.of());

        TerminEntity gespeicherterTermin = terminRepository.saveAndFlush(neuerTermin);
        TerminEntity geladenerTermin = terminRepository.findByTitel(titel);

        assertThat(geladenerTermin).isNotNull();
        logger.info(
                "Termin aus Datenbank: id={}, kalenderId={}, titel={}, beschreibung={}, anfang={}, ende={}, istGanztaegig={}, teilnehmer={}",
                geladenerTermin.getId(),
                geladenerTermin.getKalenderEntity().getId(),
                geladenerTermin.getTitel(),
                geladenerTermin.getBeschreibung(),
                geladenerTermin.getAnfang(),
                geladenerTermin.getEnde(),
                geladenerTermin.getIstGanztaegig(),
                geladenerTermin.getTeilnehmerListe());

        terminRepository.deleteById(gespeicherterTermin.getId());
        terminRepository.flush();
        entityManager.clear();

        assertThat(terminRepository.findByTitel(titel)).isNull();
    }
}
