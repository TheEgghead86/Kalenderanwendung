package kalenderanwendungtest;

import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.kalender.KalenderRepository;
import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import kalenderanwendung.domaenen.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import(UserService.class)
public class UserServiceTest {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceTest.class);

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private KalenderRepository kalenderRepository;
    @Autowired
    private UserService userService;

    @Configuration
    @EnableJpaRepositories(basePackages = "kalenderanwendung.domaenen")
    @EntityScan(basePackages = "kalenderanwendung.domaenen")
    static class DatabaseTestConfiguration {
    }

    @BeforeEach
    @Rollback(false)
    void setUp() {
        if (!userService.checkIfUserExists("DasIstEineMail@mail.com")) {

            userService.erstelleUserMitKalender("Nujabes",
                                                "Yamada",
                                                "DasIstEineMail@mail.com");

        }
    }


    @Test
    void ShowUsernameAndCalenderId() {
        UserEntity user = userRepository.findByVorname("Nujabes");
        KalenderEntity kalender = kalenderRepository.findKalenderByUserId(user.getId());

        logger.info("Gefundener Nutzer: {} {}", user.getVorname(), user.getNachname());
        logger.info("Kalender ID: {}", kalender.getId());
    }
    @Test
    void EmailExistsTest() {
        boolean result = userService.checkIfUserExists("DasIstEineMail@mail.com");

        assertEquals(true, result);
    }
}
