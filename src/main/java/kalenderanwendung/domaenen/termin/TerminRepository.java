package kalenderanwendung.domaenen.termin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TerminRepository extends JpaRepository<TerminEntity, Integer> {

    // Der Unterstrich trennt für Spring Data den Eigenschaftspfad kalenderEntity.id.
    @SuppressWarnings("PMD.MethodNamingConventions")
    List<TerminEntity> findByKalenderEntity_IdOrderByAnfangAsc(Integer kalenderId);

    @Query("SELECT DISTINCT t FROM TerminEntity t LEFT JOIN t.teilnehmerListe p "
            + "WHERE t.kalenderEntity.userEntity.id = :userId "
            + "OR p.userEntity.id = :userId ORDER BY t.anfang ASC")
    List<TerminEntity> findeKalenderTermine(@Param("userId") Integer userId);
}
