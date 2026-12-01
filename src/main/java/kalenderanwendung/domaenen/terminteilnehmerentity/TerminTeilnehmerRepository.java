package kalenderanwendung.domaenen.terminteilnehmerentity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TerminTeilnehmerRepository
        extends JpaRepository<TerminTeilnehmerEntity, TerminTeilnehmerId> {
}
