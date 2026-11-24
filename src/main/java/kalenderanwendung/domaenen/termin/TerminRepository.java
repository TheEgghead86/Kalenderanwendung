package kalenderanwendung.domaenen.termin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TerminRepository extends JpaRepository<TerminEntity, Integer> {

    List<TerminEntity> findByKalenderEntity_IdOrderByAnfangAsc(Integer kalenderId);
}
