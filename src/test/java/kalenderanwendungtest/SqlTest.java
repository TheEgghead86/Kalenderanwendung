package kalenderanwendungtest;

import kalenderanwendung.domaenen.test.TestEntity;
import kalenderanwendung.domaenen.test.TestRepository;
import org.assertj.core.api.Assertions;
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

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class SqlTest {

    private static final Logger logger = LoggerFactory.getLogger(SqlTest.class);

    @Configuration
    @EnableJpaRepositories(basePackages = "kalenderanwendung.domaenen")
    @EntityScan(basePackages = "kalenderanwendung.domaenen")
    static class DatabaseTestConfiguration {
    }

    @Autowired
    private TestRepository testRepository;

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


    @Test
    void createAndFindUserTest() {
        TestEntity neuerNutzer = new TestEntity();
        neuerNutzer.setName("Sol Badguy");
        testRepository.save(neuerNutzer);

        TestEntity gefundenerNutzer = testRepository.findByName("Sol Badguy");

        logger.info("Gefundener Nutzer aus DB: {}", gefundenerNutzer);

        Assertions.assertThat(gefundenerNutzer.getId()).isNotNull();
        Assertions.assertThat(gefundenerNutzer).isNotNull();

        Assertions.assertThat(gefundenerNutzer.getName()).isEqualTo("Sol Badguy");

        testRepository.delete(gefundenerNutzer);
    }

    @Test
    void findUserByNameTest() {

        TestEntity gefundenerNutzer = testRepository.findByName("Son Goku");

        logger.info("Gefundener Nutzer aus DB: {}", gefundenerNutzer);

        Assertions.assertThat(gefundenerNutzer).isNotNull();
        Assertions.assertThat(gefundenerNutzer.getName()).isEqualTo("Son Goku");
        Assertions.assertThat(gefundenerNutzer.getId()).isNotNull();
    }

    @Test
    void findUserByIdTest() {
        TestEntity gefundenerNutzer = testRepository.findByFavoriteColor("Orange");

        logger.info("Gefundener Nutzer aus DB: {}", gefundenerNutzer);

        Assertions.assertThat(gefundenerNutzer).isNotNull();
        Assertions.assertThat(gefundenerNutzer.getName()).isEqualTo("Son Goku");
        Assertions.assertThat(gefundenerNutzer.getId()).isNotNull();
    }
}