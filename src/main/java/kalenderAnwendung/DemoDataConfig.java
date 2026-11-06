package kalenderAnwendung;

import kalenderAnwendung.domaenen.user.UserEntity;
import kalenderAnwendung.domaenen.user.UserRepository;
import kalenderAnwendung.domaenen.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataConfig {
    Logger logger = LoggerFactory.getLogger(DemoDataConfig.class);

    @Bean
    CommandLineRunner initDemoUsers(UserService userService, UserRepository userRepository) {
        return args -> {
            logger.info("Beispiel Daten werden geprüft...");

            if (userRepository.existsByEmail("Razputin@Lasttest.com") == false) {
                logger.info("Beispiel Daten werden angelegt...");

                UserEntity neuerUser1 = userService.erstelleUserMitKalender("Razputin",
                                                                            "Aquato",
                                                                        "Razputin@Lasttest.com");

                logger.info("Demo-Nutzer {} wurde erfolgreich erstellt.", neuerUser1.getVorname());
            }

            if (userRepository.existsByEmail("Brock@Lasttest.com") == false) {

                UserEntity neuerUser2 = userService.erstelleUserMitKalender("Brock",
                                                                            "Samson",
                                                                            "Brock@Lasttest.com");
                logger.info("Demo-Nutzer {} wurde erfolgreich erstellt.", neuerUser2.getVorname());            }
        };
    }
}
