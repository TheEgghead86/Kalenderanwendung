package kalenderanwendung.domaenen.termin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TerminRepository extends JpaRepository<TerminEntity, Integer> {

    // Der Unterstrich trennt für Spring Data den Eigenschaftspfad kalenderEntity.id.
    @SuppressWarnings("PMD.MethodNamingConventions")
    List<TerminEntity> findByKalenderEntity_IdOrderByAnfangAsc(Integer kalenderId);
}
