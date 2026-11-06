package kalenderAnwendung.domaenen.user;

import jakarta.transaction.Transactional;
import kalenderAnwendung.domaenen.kalender.KalenderEntity;
import kalenderAnwendung.domaenen.kalender.KalenderRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private UserRepository userRepository;
    private KalenderRepository kalenderRepository;

    public UserService(UserRepository userRepository, KalenderRepository kalenderRepository) {
        this.userRepository = userRepository;
        this.kalenderRepository = kalenderRepository;
    }

    @Transactional
    public UserEntity erstelleUserMitKalender(String name, String lastName, String email) {

        UserEntity neuerNutzer = new UserEntity();
        neuerNutzer.setVorname(name);
        neuerNutzer.setNachname(lastName);
        neuerNutzer.setEmail(email);

        UserEntity gespeicherterUser = userRepository.save(neuerNutzer);

        KalenderEntity kalender = new KalenderEntity();
        kalender.setUserEntity(gespeicherterUser);
        kalenderRepository.save(kalender);

        return gespeicherterUser;
    }

    public Boolean checkIfUserExists(String email) {
        return userRepository.existsByEmail(email);
    }
}
