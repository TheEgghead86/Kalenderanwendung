package demo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DemoAnalyseService {

    private final JdbcTemplate jdbcTemplate;

    public DemoAnalyseService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void analyse(Integer terminId) {

        String sql = """
            EXPLAIN (ANALYZE, BUFFERS)
            SELECT *
            FROM demo
            WHERE termin_id = ?
            """;

        List<String> plan = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> rs.getString(1),
                terminId
        );

        System.out.println("\n===== EXPLAIN ANALYZE =====");
        System.out.println("Gesuchte TERMIN_ID: " + terminId);

        plan.forEach(System.out::println);

        System.out.println("===========================\n");
    }
}