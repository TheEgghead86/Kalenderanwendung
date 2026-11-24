package kalenderanwendung.ui;
import kalenderanwendung.appointment_management.Termin;
import kalenderanwendung.domaenen.user.UserRepository;
import org.springframework.stereotype.Component;
import kalenderanwendung.domaenen.user.UserEntity;
import java.util.List;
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
            if (userRepository.existsByEmailIgnoreCase(email)) {
                isValid = false;
            } else {
                System.out.println("Ungueltiger Nutzer");
            }
        }
        return userRepository.getByEmailIgnoreCase(email).getVorname();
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

    public void zeigeTermine(List<Termin> termine) {
        if (termine == null || termine.isEmpty()) {
            System.out.println("Keine Termine vorhanden.");
            return;
        }
        for (Termin termin : termine) {
            System.out.println(beschreibe(termin));
        }
    }

    public void zeigeTermin(Termin termin) {
        if (termin == null) {
            System.out.println("Kein Termin gefunden.");
            return;
        }
        System.out.println(beschreibe(termin));
    }

    public void zeigeTermine(List<Termin> termine, Integer userId) {
        if (termine == null || termine.isEmpty()) {
            System.out.println("Keine Termine vorhanden.");
            return;
        }
        for (Termin termin : termine) {
            if (userId.equals(termin.getTerminOwnerId())) {
                zeigeTermin(termin);
            }
        }
        List<Termin> einladungen = termine.stream()
                .filter(termin -> !userId.equals(termin.getTerminOwnerId())).toList();
        if (!einladungen.isEmpty()) {
            System.out.println("----------------------------------------");
            System.out.println("Eingeladene Termine:");
            zeigeTermine(einladungen);
        }
    }

    private String beschreibe(Termin termin) {
        return "ID: " + termin.getId()
                + " | Titel: " + termin.getTitel()
                + " | " + (termin.isGanztaegig()
                        ? "ganztägig am " + termin.getBegin().toLocalDate()
                        : "Beginn: " + termin.getBegin() + " | Ende: " + termin.getEnd())
                + " | Owner: " + termin.getTerminOwner();
    }

    public UserEntity benutzerAnmelden(Scanner scanner) {
        while (true) {
            System.out.println("Email eingeben");
            String email = scanner.nextLine().strip();

            UserEntity benutzer = userRepository.findByEmailIgnoreCase(email);

            if (benutzer != null) {
                return benutzer;
            }

            System.out.println("Ungültiger Nutzer");
        }
    }
}
