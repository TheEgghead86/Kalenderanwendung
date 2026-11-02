package kalenderanwendungunittests;

import kalenderanwendung.domaenen.TestEntity;
import kalenderanwendung.domaenen.TestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SqlTestKlasseTest {

    private static final Logger logger = LoggerFactory.getLogger(SqlTestKlasseTest.class);

    @Configuration
    @EnableJpaRepositories(basePackages = "kalenderanwendung.domaenen")
    @EntityScan(basePackages = "kalenderanwendung.domaenen")
    static class DatabaseTestConfiguration {
    }

    @BeforeEach
    @Rollback(false)
    void setUp() {
        if (testRepository.findByName("Son Goku") == null) {
            TestEntity neuerNutzer = new TestEntity();
            neuerNutzer.setName("Son Goku");
            neuerNutzer.setFavoriteColor("Orange");
            testRepository.save(neuerNutzer);
        }
    }

    @Autowired
    private TestRepository testRepository;

    @Test
    void createAndFindUserTest() {
        TestEntity neuerNutzer = new TestEntity();
        neuerNutzer.setName("Sol Badguy");
        testRepository.save(neuerNutzer);

        TestEntity gefundenerNutzer = testRepository.findByName("Sol Badguy");

        logger.info("Gefundener Nutzer aus DB: {}", gefundenerNutzer);

        assertEquals(gefundenerNutzer.getId() != null, true);
        assertEquals("Sol Badguy", gefundenerNutzer.getName());

        testRepository.delete(gefundenerNutzer);
    }

    @Test
    void findUserByNameTest() {

        TestEntity gefundenerNutzer = testRepository.findByName("Son Goku");

        logger.info("Gefundener Nutzer aus DB: {}", gefundenerNutzer);

        assertEquals(true, gefundenerNutzer != null);
        assertEquals(true, gefundenerNutzer.getName().equals("Son Goku"));
        assertEquals(true, gefundenerNutzer.getId() != null);
    }

    @Test
    void findUserByIdTest() {
        TestEntity gefundenerNutzer = testRepository.findByFavoriteColor("Orange");

        logger.info("Gefundener Nutzer aus DB: {}", gefundenerNutzer);

        assertEquals(true, gefundenerNutzer != null);
        assertEquals(true, gefundenerNutzer.getName().equals("Son Goku"));
        assertEquals(true, gefundenerNutzer.getId() != null);
    }
}