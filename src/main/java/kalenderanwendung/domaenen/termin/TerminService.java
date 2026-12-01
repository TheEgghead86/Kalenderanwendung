package kalenderanwendung.domaenen.termin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerService;
import kalenderanwendung.exceptions.TerminNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.NoTransactionException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

@Service
public class TerminService {

    private static final Logger logger = LoggerFactory.getLogger(TerminService.class);

    private final TerminRepository terminRepository;
    private final KalenderRepository kalenderRepository;
    private final TerminTeilnehmerService terminTeilnehmerService;

    @PersistenceContext
    private EntityManager entityManager;

    public TerminService(TerminRepository terminRepository,
                         KalenderRepository kalenderRepository,
                         TerminTeilnehmerService terminTeilnehmerService) {
        this.terminRepository = terminRepository;
        this.kalenderRepository = kalenderRepository;
        this.terminTeilnehmerService = terminTeilnehmerService;
    }

    @Transactional
    public TerminEntity speichereTermin(Integer kalenderId, Termin termin) {
        if (kalenderId == null || termin == null) {
            throw new IllegalArgumentException(
                    "Kalender-ID und Termin dürfen nicht null sein.");
        }

        validiere(termin);

        KalenderEntity kalender = findeKalender(kalenderId);

        TerminEntity entity = new TerminEntity();
        entity.setKalenderEntity(kalender);
        entity.setTitel(termin.getTitel());
        entity.setBeschreibung(termin.getNotiz());
        entity.setAnfang(Timestamp.valueOf(termin.getBegin()));
        entity.setEnde(Timestamp.valueOf(termin.getEnd()));
        entity.setIstGanztaegig(termin.isGanztaegig());
        terminTeilnehmerService.syncTeilnehmer(entity, termin.getTeilnehmer());

        return terminRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public List<Termin> findeKalenderTermine(Integer userId) {
        if (userId == null) {
            throw new IllegalArgumentException("Die Benutzer-ID darf nicht null sein.");
        }
        return terminRepository.findeKalenderTermine(userId).stream()
                .map(TerminMapper::zuTermin)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Termin> findeTermine(Integer userId) {
        if (userId == null) {
            throw new IllegalArgumentException("Die Benutzer-ID darf nicht null sein.");
        }
        KalenderEntity kalender = kalenderRepository.findKalenderByUserId(userId);
        if (kalender == null || Boolean.TRUE.equals(kalender.getIstgeloescht())) {
            throw new IllegalArgumentException(
                    "Für diesen Benutzer wurde kein Kalender gefunden.");
        }
        return terminRepository
                .findByKalenderEntity_IdOrderByAnfangAsc(kalender.getId()).stream()
                .map(TerminMapper::zuTermin)
                .toList();
    }

    @Transactional(readOnly = true)
    public Termin findeTermin(Integer terminId, Integer userId) {
        return TerminMapper.zuTermin(findeTerminEntity(terminId, userId));
    }

    @Transactional
    public void entferneEigeneTeilnahme(Integer userId, Integer terminId) {
        if (userId == null || terminId == null) {
            throw new IllegalArgumentException("Benutzer-ID und Termin-ID sind erforderlich.");
        }
        TerminEntity termin = terminRepository.findById(terminId)
                .orElseThrow(() -> new IllegalArgumentException("Der Termin wurde nicht gefunden."));
        if (termin.getKalenderEntity() != null
                && termin.getKalenderEntity().getUserEntity() != null
                && userId.equals(termin.getKalenderEntity().getUserEntity().getId())) {
            throw new IllegalArgumentException("Der Besitzer kann seine Teilnahme nicht entfernen.");
        }
        if (termin.getTeilnehmerListe() == null
                || !termin.getTeilnehmerListe().removeIf(teilnahme ->
                        teilnahme.getUserEntity() != null
                                && userId.equals(teilnahme.getUserEntity().getId()))) {
            throw new IllegalArgumentException("Du bist kein Teilnehmer dieses Termins.");
        }
        terminRepository.saveAndFlush(termin);
    }

    /**
     * Ändert einen Termin. Alle Änderungen laufen in einer Transaktion; bei
     * jedem Fehler wird explizit rollback-only gesetzt und der ursprüngliche
     * Zustand im Persistence Context wiederhergestellt.
     */
    @Transactional(rollbackFor = Exception.class)
    public void aendereTermin(Integer userId, Integer terminId, Termin aenderung) {
        TerminEntity entity = null;
        try {
            entity = findeTerminEntity(terminId, userId);
            validiere(aenderung);

            // Der Termin-Owner ist implizit der User des Kalenders und wird nie angefasst.
            entity.setTitel(aenderung.getTitel());
            entity.setBeschreibung(aenderung.getNotiz());
            entity.setAnfang(Timestamp.valueOf(aenderung.getBegin()));
            entity.setEnde(Timestamp.valueOf(aenderung.getEnd()));
            entity.setIstGanztaegig(aenderung.isGanztaegig());
            terminTeilnehmerService.syncTeilnehmer(entity, aenderung.getTeilnehmer());

            // saveAndFlush lässt DB-Fehler noch innerhalb der Transaktion auftreten.
            terminRepository.saveAndFlush(entity);
        } catch (Exception e) {
            markRollback();
            if (entity != null) {
                try {
                    entityManager.refresh(entity);
                } catch (Exception refreshFehler) {
                    logger.debug("Der Persistence Context konnte nicht aufgefrischt werden.",
                            refreshFehler);
                }
            }
            throw new TerminUpdateException(
                    "Der Termin konnte nicht aktualisiert werden: " + e.getMessage(), e);
        }
    }

    void markRollback() {
        try {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        } catch (NoTransactionException e) {
            logger.debug("Kein aktiver Transaktionskontext für den Rollback vorhanden.");
        }
    }

    private TerminEntity findeTerminEntity(Integer terminId, Integer userId) {
        if (terminId == null || userId == null) {
            throw new IllegalArgumentException(
                    "Termin-ID und Benutzer-ID dürfen nicht null sein.");
        }
        TerminEntity termin = terminRepository.findById(terminId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Der Termin wurde nicht gefunden."));

        if (Boolean.TRUE.equals(termin.isIstGeloescht())) {
            throw new IllegalArgumentException("Der Termin wurde gelöscht.");
        }
        KalenderEntity kalender = kalenderRepository.findKalenderByUserId(userId);
        if (kalender == null) {
            throw new IllegalArgumentException(
                    "Für diesen Benutzer wurde kein Kalender gefunden.");
        }
        if (termin.getKalenderEntity() == null
                || termin.getKalenderEntity().getId() == null
                || !kalender.getId().equals(termin.getKalenderEntity().getId())) {
            throw new IllegalArgumentException(
                    "Der Termin gehört nicht zum Kalender des angemeldeten Benutzers.");
        }
        if (Boolean.TRUE.equals(kalender.getIstgeloescht())) {
            throw new IllegalArgumentException(
                    "In einem gelöschten Kalender können keine Termine geändert werden.");
        }
        return termin;
    }

    private KalenderEntity findeKalender(Integer kalenderId) {
        KalenderEntity kalender = kalenderRepository.findById(kalenderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Der Kalender wurde nicht gefunden."));
        if (Boolean.TRUE.equals(kalender.getIstgeloescht())) {
            throw new IllegalArgumentException(
                    "In einem gelöschten Kalender können "
                            + "keine Termine erstellt werden.");
        }
        return kalender;
    }

    private void validiere(Termin termin) {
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

    public List<TerminEntity> getTermineFuerBenutzer(Integer benutzerId) {
        if (benutzerId == null) {
            throw new IllegalArgumentException("Benutzer-ID darf nicht null sein.");
        }
        KalenderEntity kalender = findeAktivenKalenderFuerBenutzer(benutzerId);
        return terminRepository.findByKalenderEntityId(kalender.getId());
    }

    public List<TerminEntity> getTermineFuerBenutzerUndDatum(Integer benutzerId, LocalDate tag) {
        if (benutzerId == null || tag == null) {
            throw new IllegalArgumentException("Benutzer-ID und Datum dürfen nicht null sein.");
        }

        KalenderEntity kalender = findeAktivenKalenderFuerBenutzer(benutzerId);
        return terminRepository.findByKalenderUndTag(kalender.getId(), tag);
    }

    @Transactional
    public void historisiereTerminFuerBenutzer(int terminId, Integer benutzerId) {
        if (benutzerId == null) {
            throw new IllegalArgumentException("Benutzer-ID darf nicht null sein.");
        }

        KalenderEntity kalender = findeAktivenKalenderFuerBenutzer(benutzerId);

        TerminEntity termin = terminRepository.findById(terminId)
                .orElseThrow(() -> new TerminNotFoundException(
                        "Termin mit der ID " + terminId + " wurde nicht gefunden."));

        KalenderEntity terminKalender = termin.getKalenderEntity();
        if (terminKalender == null || !kalender.getId().equals(terminKalender.getId())) {
            throw new TerminNotFoundException(
                    "Termin mit der ID " + terminId + " gehört nicht zum Kalender des angemeldeten Benutzers.");
        }

        terminRepository.historisiereTerminById(terminId);
    }

    private KalenderEntity findeAktivenKalenderFuerBenutzer(Integer benutzerId) {
        return kalenderRepository.findByUserEntityId(benutzerId) // ggf. an euren Feldnamen anpassen
                .filter(k -> !Boolean.TRUE.equals(k.getIstgeloescht()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kein aktiver Kalender für Benutzer-ID " + benutzerId + " gefunden."));
    }
}
