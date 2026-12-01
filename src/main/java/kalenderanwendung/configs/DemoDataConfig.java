package kalenderanwendung.configs;

import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import kalenderanwendung.domaenen.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataConfig {
    Logger logger = LoggerFactory.getLogger(DemoDataConfig.class);

    @Bean
    @SuppressWarnings("PMD.GuardLogStatement")
    CommandLineRunner initDemoUsers(UserService userService, UserRepository userRepository) {
        return args -> {
            logger.info("Beispiel Daten werden geprüft...");

            if (userRepository.existsByEmailIgnoreCase("Razputin@Lasttest.com") == false) {
                logger.info("Beispiel Daten werden angelegt...");

                UserEntity neuerUser1 = userService.erstelleUserMitKalender("Razputin",
                                                                            "Aquato",
                                                                        "Razputin@Lasttest.com");

                logger.info("Demo-Nutzer {} wurde erfolgreich erstellt.", neuerUser1.getVorname());
            }

            if (userRepository.existsByEmailIgnoreCase("Brock@Lasttest.com") == false) {

                UserEntity neuerUser2 = userService.erstelleUserMitKalender("Brock",
                                                                            "Samson",
                                                                            "Brock@Lasttest.com");
                logger.info("Demo-Nutzer {} wurde erfolgreich erstellt.", neuerUser2.getVorname());            }
        };
    }
}
