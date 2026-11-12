package demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DemoRepository
        extends JpaRepository<DemoEntity, Integer> {

    @Query(value = """
        SELECT *
        FROM demo
        WHERE termin_id = :terminId
        """, nativeQuery = true)
    List<DemoEntity> findByTerminId(
            @Param("terminId") Integer terminId
    );
}
