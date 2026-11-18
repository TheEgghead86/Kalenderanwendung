package kalenderanwendung.domaenen.termin;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TerminRepository extends JpaRepository<TerminEntity, Integer> {
    TerminEntity findByTitel(String titel);
}
