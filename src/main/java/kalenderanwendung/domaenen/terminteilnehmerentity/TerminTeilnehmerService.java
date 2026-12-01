
package kalenderanwendung.domaenen.terminteilnehmerentity;

import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Synchronisiert die Teilnehmerliste eines Termins mit den gewünschten Namen. */
@Service
public class TerminTeilnehmerService {

    private final UserRepository userRepository;

    public TerminTeilnehmerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void pruefeTeilnehmer(List<String> namen) {
        findeTeilnehmer(namen);
    }

    public void pruefeTeilnehmer(List<String> namen, Integer ownerId) {
        pruefeBesitzer(findeTeilnehmer(namen), ownerId);
    }

    private void pruefeBesitzer(
            Map<Integer, UserEntity> teilnehmer,
            Integer ownerId) {

        if (ownerId != null && teilnehmer.containsKey(ownerId)) {
            throw new IllegalArgumentException(
                    "Der Besitzer ist bereits am Termin beteiligt und darf nicht zusätzlich "
                            + "als Teilnehmer eingetragen werden.");
        }
    }

    public void syncTeilnehmer(TerminEntity termin, List<?> namen) {
        if (termin == null) {
            throw new IllegalArgumentException(
                    "Der Termin darf nicht null sein.");
        }

        if (termin.getTeilnehmerListe() == null) {
            termin.setTeilnehmerListe(new ArrayList<>());
        }

        List<TerminTeilnehmerEntity> aktuelle = termin.getTeilnehmerListe();

        Map<Integer, TerminTeilnehmerEntity> vorhandene = new HashMap<>();

        for (TerminTeilnehmerEntity teilnahme : aktuelle) {
            if (teilnahme.getUserEntity() != null
                    && teilnahme.getUserEntity().getId() != null) {
                vorhandene.put(
                        teilnahme.getUserEntity().getId(),
                        teilnahme
                );
            }
        }

        Map<Integer, UserEntity> userById = findeTeilnehmer(namen);

        if (termin.getKalenderEntity() != null
                && termin.getKalenderEntity().getUserEntity() != null) {
            pruefeBesitzer(
                    userById,
                    termin.getKalenderEntity().getUserEntity().getId()
            );
        }

        Set<Integer> gewuenscht = userById.keySet();

        // Die gemanagte Collection wird in-place geändert,
        // damit orphanRemoval greift.
        aktuelle.removeIf(teilnahme ->
                teilnahme.getUserEntity() == null
                        || !gewuenscht.contains(
                        teilnahme.getUserEntity().getId()
                )
        );

        for (Integer userId : gewuenscht) {
            if (!vorhandene.containsKey(userId)) {
                TerminTeilnehmerEntity neu = new TerminTeilnehmerEntity();
                neu.setTerminEntity(termin);
                neu.setUserEntity(userById.get(userId));
                neu.setTeilgenommen(false);
                aktuelle.add(neu);
            }
        }
    }

    private Map<Integer, UserEntity> findeTeilnehmer(List<?> namen) {
        Map<Integer, UserEntity> userById = new LinkedHashMap<>();

        List<?> eingaben = namen == null ? List.of() : namen;

        for (Object name : eingaben) {
            if (name == null) {
                continue;
            }

            String vorname = name.toString().strip();

            if (vorname.isEmpty()) {
                continue;
            }

            UserEntity user = userRepository.findByVorname(vorname);


            if (user == null) {
                throw new IllegalArgumentException(
                        "Der Teilnehmer '" + vorname
                                + "' wurde nicht gefunden.");
            }

            userById.put(user.getId(), user);
        }

        return userById;
    }
}
