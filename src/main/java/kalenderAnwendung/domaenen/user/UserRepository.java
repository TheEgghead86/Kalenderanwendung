package kalenderAnwendung.domaenen.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Integer> {
    UserEntity findByNachname(String Nachname);

    UserEntity findByVorname(String vorname);
    UserEntity findByEmail(String email);
    Boolean existsByEmail(String email);
    UserEntity getByEmail(String email);
}
