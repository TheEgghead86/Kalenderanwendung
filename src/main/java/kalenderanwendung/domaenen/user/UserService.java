package kalenderanwendung.domaenen.user;

import jakarta.transaction.Transactional;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final KalenderRepository kalenderRepository;

    public UserService(UserRepository userRepository, KalenderRepository kalenderRepository) {
        this.userRepository = userRepository;
        this.kalenderRepository = kalenderRepository;
    }

    @Transactional
    public UserEntity erstelleUserMitKalender(String name, String lastName, String email) {
        if (name == null || name.isBlank()
                || lastName == null || lastName.isBlank()
                || email == null || email.isBlank()) {
            logger.warn("Registrierung abgelehnt: Pflichtfelder unvollständig (E-Mail={}).", email);
            throw new IllegalArgumentException("Vorname, Nachname und E-Mail dürfen nicht leer sein.");
        }

        String bereinigteEmail = email.strip();
        if (checkIfUserExists(bereinigteEmail)) {
            logger.warn("Registrierung abgelehnt: E-Mail '{}' existiert bereits.", bereinigteEmail);
            throw new IllegalArgumentException("Ein Nutzer mit dieser E-Mail existiert bereits.");
        }

        UserEntity neuerNutzer = new UserEntity();
        neuerNutzer.setVorname(name.strip());
        neuerNutzer.setNachname(lastName.strip());
        neuerNutzer.setEmail(bereinigteEmail);

        UserEntity gespeicherterUser = userRepository.save(neuerNutzer);
        Integer userId = gespeicherterUser.getId();

        KalenderEntity kalender = new KalenderEntity();
        kalender.setUserEntity(gespeicherterUser);
        kalenderRepository.save(kalender);

        logger.info("Nutzer ID={} mit Kalender angelegt (E-Mail={}).", userId, bereinigteEmail);
        return gespeicherterUser;
    }

    public boolean checkIfUserExists(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        Boolean exists = userRepository.existsByEmailIgnoreCase(email.strip());
        return Boolean.TRUE.equals(exists);
    }
}