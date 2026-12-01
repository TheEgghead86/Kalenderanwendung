package kalenderanwendung.domaenen.termin;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TerminCleanUpService {
    private static final Logger logger = LoggerFactory.getLogger(TerminCleanUpService.class);


    private final TerminRepository terminRepository;

    public TerminCleanUpService(TerminRepository terminRepository) {
        this.terminRepository = terminRepository;
    }

    @Scheduled(cron = "0 0 6 * * ?")
    @Transactional
    public void cleanupDeletedAppointments() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);

        terminRepository.loescheTeilnehmerAlterTermine(cutoffDate);
        terminRepository.loescheAlteTermineendgueltigNachDreizigTage(cutoffDate);

        logger.info("Alte Termine vor dem {} wurden endgültig gelöscht.",  cutoffDate);
    }
}