package kalenderanwendung.ui;

import kalenderanwendung.domaenen.user.UserEntity;
import kalenderanwendung.domaenen.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class UserInterface {

    private static final Logger logger = LoggerFactory.getLogger(UserInterface.class);
    private final UserRepository userRepository;

    public UserInterface(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public static void clearScreen() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    public static void hauptFenster(String username) {
        clearScreen();
        logger.debug("Hauptmenü geöffnet für Benutzer '{}'", username);
        System.out.println("=== Kalender Anwendung ===");
        System.out.println("Hallo " + username);
        System.out.println();
        System.out.println("  1. Kalender anzeigen");
        System.out.println("  2. Kalender bearbeiten");
        System.out.println("  3. Logout");
        System.out.println("  4. Beenden");
        System.out.println();
    }

    public static void kalenderBearbeiten() {
        clearScreen();
        logger.debug("Menü 'Kalender bearbeiten' geöffnet");
        System.out.println("=== Kalender bearbeiten ===");
        System.out.println();
        System.out.println("  1. Termin erstellen");
        System.out.println("  2. Termin löschen");
        System.out.println("  3. Termin anpassen");
        System.out.println();
    }

    public UserEntity benutzerAnmelden(Scanner scanner) {
        clearScreen();
        logger.debug("Login-Dialog gestartet");
        System.out.println("=== Login ===");
        String meldung = null;

        while (true) {
            if (meldung != null) {
                System.out.println(meldung);
                System.out.println();
            }
            System.out.print("Email: ");
            String email = scanner.nextLine().strip();

            UserEntity benutzer = userRepository.findByEmail(email);
            if (benutzer != null) {
                Integer id = benutzer.getId();
                logger.info("Erfolgreicher Login für Benutzer ID={}", id);
                return benutzer;
            }
            logger.warn("Fehlgeschlagener Login-Versuch für E-Mail '{}'", email);
            meldung = "Ungültiger Nutzer. Bitte erneut versuchen.";
        }
    }
}