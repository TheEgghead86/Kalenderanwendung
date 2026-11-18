package kalenderanwendung.domaenen.termin;

import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.exceptions.TerminNotFoundException;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

@Service
public class TerminService {

    private final TerminRepository terminRepository;
    private final KalenderRepository kalenderRepository;

    public TerminService(TerminRepository terminRepository,
                         KalenderRepository kalenderRepository) {
        this.terminRepository = terminRepository;
        this.kalenderRepository = kalenderRepository;
    }

    @Transactional
    public TerminEntity speichereTermin(Integer kalenderId, Termin termin) {
        if (kalenderId == null || termin == null) {
            throw new IllegalArgumentException(
                    "Kalender-ID und Termin dürfen nicht null sein.");
        }

        if (termin.getTitel() == null || termin.getTitel().isBlank()) {
            throw new IllegalArgumentException(
                    "Ein Termin benötigt einen Titel.");
        }

        if (termin.getTitel().length() > 255) {
            throw new IllegalArgumentException(
                    "Der Titel darf höchstens 255 Zeichen enthalten.");
        }

        if (termin.getBegin() == null || termin.getEnd() == null
                || !termin.getEnd().isAfter(termin.getBegin())) {
            throw new IllegalArgumentException(
                    "Beginn und Ende sind erforderlich; "
                            + "das Ende muss nach dem Beginn liegen.");
        }

        KalenderEntity kalender = kalenderRepository.findById(kalenderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Der Kalender wurde nicht gefunden."));

        if (Boolean.TRUE.equals(kalender.getIstgeloescht())) {
            throw new IllegalArgumentException(
                    "In einem gelöschten Kalender können "
                            + "keine Termine erstellt werden.");
        }

        TerminEntity entity = new TerminEntity();
        entity.setKalenderEntity(kalender);
        entity.setTitel(termin.getTitel());
        entity.setBeschreibung(termin.getNotiz());
        entity.setAnfang(Timestamp.valueOf(termin.getBegin()));
        entity.setEnde(Timestamp.valueOf(termin.getEnd()));
        entity.setIstGanztaegig(false);

        return terminRepository.save(entity);
    }

    public List<TerminEntity> getTermineFuerDatum(LocalDate tag) {
        return terminRepository.findByKalenderByTag(tag);
    }

    @Transactional
    public void historisiereTermin(int terminId) {
        if (!terminRepository.existsById(terminId)) {
            throw new TerminNotFoundException("Termin mit der ID " + terminId + " wurde nicht gefunden.");
        }

        terminRepository.historisiereTerminById(terminId);
    }
}