package kalenderanwendung.ui;
import kalenderanwendung.domaenen.user.UserRepository;
import org.springframework.stereotype.Component;
import kalenderanwendung.domaenen.user.UserEntity;
import java.util.Scanner;

@Component
public class UserInterface {

    private final UserRepository userRepository;

    public UserInterface(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String bentuzerAnmeldung(Scanner sc){
        boolean isValid = true;
        String email = "";

        while(isValid) {
            System.out.println("Email eingeben");
            email = sc.nextLine();
            if (userRepository.existsByEmail(email)) {
                isValid = false;
            } else {
                System.out.println("Ungueltiger Nutzer");
            }
        }
        return userRepository.getByEmail(email).getVorname();
    }

    public static void hauptFenster(String username) {

        System.out.println("Hallo " + username);

        System.out.println("1. Kalender anzeigen");

        System.out.println("2. Kalender bearbeiten");

        System.out.println("3. Logout");

        System.out.println("4. Beenden");

    }

    public static void kalenderBearbeiten() {
        System.out.println("1. Termin erstellen");

        System.out.println("2. Termin löschen");

        System.out.println("3. Termin anpassen");
    }

    public UserEntity benutzerAnmelden(Scanner scanner) {
        while (true) {
            System.out.println("Email eingeben");
            String email = scanner.nextLine().strip();

            UserEntity benutzer = userRepository.findByEmail(email);

            if (benutzer != null) {
                return benutzer;
            }

            System.out.println("Ungültiger Nutzer");
        }
    }
}
