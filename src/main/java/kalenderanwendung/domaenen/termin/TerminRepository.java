package kalenderanwendung.domaenen.termin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TerminRepository extends JpaRepository<TerminEntity, Integer> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE TerminEntity t SET t.istGeloescht = true, t.istGeloeschtAm = CURRENT_TIMESTAMP WHERE t.id = :id")
    void historisiereTerminById(@Param("id") int id);

    @Modifying
    @Query("DELETE FROM TerminEntity t WHERE t.istGeloescht = true AND t.istGeloeschtAm < :cutoffDate")
    void loescheAlteTermineendgueltigNachDreizigTage(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Modifying
    @Query("""
        DELETE FROM TerminTeilnehmerEntity tt
        WHERE tt.terminEntity.id IN (
            SELECT t.id FROM TerminEntity t
            WHERE t.istGeloescht = true AND t.istGeloeschtAm < :cutoffDate
        )
        """)
    void loescheTeilnehmerAlterTermine(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("SELECT t FROM TerminEntity t WHERE CAST(t.anfang AS LocalDate) = :tag AND t.istGeloescht = false")
    List<TerminEntity> findByKalenderByTag(@Param("tag") LocalDate tag);

    @Query("""
        SELECT t FROM TerminEntity t
        WHERE t.kalenderEntity.id = :kalenderId
          AND CAST(t.anfang AS LocalDate) = :tag
          AND t.istGeloescht = false
        """)
    List<TerminEntity> findByKalenderUndTag(
            @Param("kalenderId") Integer kalenderId,
            @Param("tag") LocalDate tag
    );
    @Query("SELECT t FROM TerminEntity t WHERE t.kalenderEntity.id = :kalenderId AND t.istGeloescht = false")
    List<TerminEntity> findByKalenderEntityId(@Param("kalenderId") Integer kalenderId);

    // Der Unterstrich trennt für Spring Data den Eigenschaftspfad kalenderEntity.id.
    @SuppressWarnings("PMD.MethodNamingConventions")
    @Query("""
        SELECT t FROM TerminEntity t
        WHERE t.kalenderEntity.id = :kalenderId AND t.istGeloescht = false
        ORDER BY t.anfang ASC
        """)
    List<TerminEntity> findByKalenderEntity_IdOrderByAnfangAsc(@Param("kalenderId") Integer kalenderId);

    @Query("SELECT DISTINCT t FROM TerminEntity t LEFT JOIN t.teilnehmerListe p "
            + "WHERE t.istGeloescht = false AND (t.kalenderEntity.userEntity.id = :userId "
            + "OR p.userEntity.id = :userId) ORDER BY t.anfang ASC")
    List<TerminEntity> findeKalenderTermine(@Param("userId") Integer userId);
}
