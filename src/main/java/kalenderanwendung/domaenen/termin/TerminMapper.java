package kalenderanwendung.domaenen.termin;

import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Mappt Termin-Entitäten auf das fachliche Datenobjekt. */
public final class TerminMapper {

    private TerminMapper() {
    }

    public static Termin zuTermin(TerminEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Der Termin darf nicht null sein.");
        }

        String owner = null;
        Integer ownerId = null;

        if (entity.getKalenderEntity() != null
                && entity.getKalenderEntity().getUserEntity() != null) {
            owner = entity.getKalenderEntity().getUserEntity().getVorname();
            ownerId = entity.getKalenderEntity().getUserEntity().getId();
        }

        List<String> teilnehmer = new ArrayList<>();
        if (entity.getTeilnehmerListe() != null) {
            for (TerminTeilnehmerEntity teilnahme : entity.getTeilnehmerListe()) {
                if (teilnahme.getUserEntity() != null) {
                    teilnehmer.add(teilnahme.getUserEntity().getVorname());
                }
            }
        }

        LocalDateTime begin = entity.getAnfang() == null
                ? null : entity.getAnfang().toLocalDateTime();

        LocalDateTime ende = entity.getEnde() == null
                ? null : entity.getEnde().toLocalDateTime();

        Termin termin = new Termin(
                owner,
                entity.getTitel(),
                begin,
                ende,
                entity.getBeschreibung(),
                List.copyOf(teilnehmer)
        );

        termin.setId(entity.getId());
        termin.setTerminOwnerId(ownerId);
        termin.setGanztaegig(Boolean.TRUE.equals(entity.getIstGanztaegig()));

        return termin;
    }
}
