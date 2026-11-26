package kalenderanwendung.domaenen.kalender;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface KalenderRepository extends JpaRepository<KalenderEntity, Integer> {

    @Query("SELECT k FROM KalenderEntity k WHERE k.userEntity.id = :userId")
    KalenderEntity findKalenderByUserId(@Param("userId") Integer userId);

    Optional<KalenderEntity> findByUserEntityId(Integer userId);
}
