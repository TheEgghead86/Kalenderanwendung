
package kalenderanwendung.domaenen.termin;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerService;
import kalenderanwendung.exceptions.TerminNotFoundException;
import kalenderanwendung.exceptions.TerminUpdateException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

@Service
public class TerminService {

    private final TerminRepository terminRepository;
    private final KalenderRepository kalenderRepository;
    private final TerminTeilnehmerService terminTeilnehmerService;

    public TerminService(
            TerminRepository terminRepository,
            KalenderRepository kalenderRepository,
            TerminTeilnehmerService terminTeilnehmerService) {

        this.terminRepository = terminRepository;
        this.kalenderRepository = kalenderRepository;
        this.terminTeilnehmerService = terminTeilnehmerService;
    }

    @Transactional
    public TerminEntity speichereTermin(Integer kalenderId, Termin termin) {
        validiere(termin);

        KalenderEntity kalender = kalenderRepository.findById(kalenderId)
                .filter(k -> !Boolean.TRUE.equals(k.getIstgeloescht()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kein aktiver Kalender gefunden."));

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
        return terminRepository.findeKalenderTermine(userId).stream()
                .map(TerminMapper::zuTermin)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Termin> findeTermine(Integer userId) {
        KalenderEntity kalender = findeAktivenKalenderFuerBenutzer(userId);

        return terminRepository
                .findByKalenderEntity_IdOrderByAnfangAsc(kalender.getId())
                .stream()
                .map(TerminMapper::zuTermin)
                .toList();
    }

    @Transactional(readOnly = true)
    public Termin findeTermin(Integer terminId, Integer userId) {
        return TerminMapper.zuTermin(findeTerminEntity(terminId, userId));
    }

    @Transactional
    public void entferneEigeneTeilnahme(Integer userId, Integer terminId) {
        TerminEntity termin = terminRepository.findById(terminId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Der Termin wurde nicht gefunden."));

        KalenderEntity kalender = termin.getKalenderEntity();

        if (Boolean.TRUE.equals(termin.isIstGeloescht())
                || Boolean.TRUE.equals(kalender.getIstgeloescht())) {
            throw new IllegalArgumentException(
                    "Der Termin ist nicht mehr verfügbar.");
        }

        if (userId.equals(kalender.getUserEntity().getId())) {
            throw new IllegalArgumentException(
                    "Der Besitzer kann seine Teilnahme nicht entfernen.");
        }

        if (!termin.getTeilnehmerListe().removeIf(teilnahme ->
                userId.equals(teilnahme.getUserEntity().getId()))) {
            throw new IllegalArgumentException(
                    "Du bist kein Teilnehmer dieses Termins.");
        }

        terminRepository.saveAndFlush(termin);
    }

    @Transactional
    public void aendereTermin(Integer userId, Integer terminId, Termin aenderung) {
        try {
            TerminEntity entity = findeTerminEntity(terminId, userId);
            validiere(aenderung);

            entity.setTitel(aenderung.getTitel());
            entity.setBeschreibung(aenderung.getNotiz());
            entity.setAnfang(Timestamp.valueOf(aenderung.getBegin()));
            entity.setEnde(Timestamp.valueOf(aenderung.getEnd()));
            entity.setIstGanztaegig(aenderung.isGanztaegig());

            terminTeilnehmerService.syncTeilnehmer(
                    entity, aenderung.getTeilnehmer());

            terminRepository.saveAndFlush(entity);

        } catch (Exception e) {
            throw new TerminUpdateException(
                    "Der Termin konnte nicht aktualisiert werden: " + e.getMessage(), e);
        }
    }

    private TerminEntity findeTerminEntity(Integer terminId, Integer userId) {
        TerminEntity termin = terminRepository.findById(terminId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Der Termin wurde nicht gefunden."));

        if (Boolean.TRUE.equals(termin.isIstGeloescht())) {
            throw new IllegalArgumentException("Der Termin wurde gelöscht.");
        }

        KalenderEntity kalender = findeAktivenKalenderFuerBenutzer(userId);

        if (!kalender.getId().equals(termin.getKalenderEntity().getId())) {
            throw new IllegalArgumentException(
                    "Der Termin gehört nicht zum Kalender des angemeldeten Benutzers.");
        }

        return termin;
    }

    private KalenderEntity findeAktivenKalenderFuerBenutzer(Integer benutzerId) {
        return kalenderRepository.findKalenderByUserId(benutzerId)
                .filter(k -> !Boolean.TRUE.equals(k.getIstgeloescht()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kein aktiver Kalender für Benutzer-ID "
                                + benutzerId + " gefunden."));
    }

    private void validiere(Termin termin) {
        if (termin == null) {
            throw new IllegalArgumentException("Der Termin darf nicht null sein.");
        }

        if (termin.getTitel() == null || termin.getTitel().isBlank()) {
            throw new IllegalArgumentException("Ein Termin benötigt einen Titel.");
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

    @Transactional(readOnly = true)
    public List<TerminEntity> getTermineFuerDatum(LocalDate tag) {
        return terminRepository.findByKalenderByTag(tag);
    }

    @Transactional
    public void historisiereTermin(int terminId) {
        if (!terminRepository.existsById(terminId)) {
            throw new TerminNotFoundException(
                    "Termin mit der ID " + terminId + " wurde nicht gefunden.");
        }

        terminRepository.historisiereTerminById(terminId);
    }

    @Transactional(readOnly = true)
    public List<TerminEntity> getTermineFuerBenutzerUndDatum(
            Integer benutzerId, LocalDate tag) {

        KalenderEntity kalender = findeAktivenKalenderFuerBenutzer(benutzerId);
        return terminRepository.findByKalenderUndTag(kalender.getId(), tag);
    }

    @Transactional
    public void historisiereTerminFuerBenutzer(int terminId, Integer benutzerId) {
        KalenderEntity kalender = findeAktivenKalenderFuerBenutzer(benutzerId);

        TerminEntity termin = terminRepository.findById(terminId)
                .orElseThrow(() -> new TerminNotFoundException(
                        "Termin mit der ID " + terminId + " wurde nicht gefunden."));

        if (Boolean.TRUE.equals(termin.isIstGeloescht())
                || !kalender.getId().equals(termin.getKalenderEntity().getId())) {
            throw new TerminNotFoundException(
                    "Der Termin wurde nicht gefunden oder gehört nicht zu deinem Kalender.");
        }

        terminRepository.historisiereTerminById(terminId);
    }
}
