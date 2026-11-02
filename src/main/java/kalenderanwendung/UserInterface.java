package kalenderanwendung;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
@SuppressWarnings("PMD.SystemPrintln")
public class UserInterface {

    public String userChoice(Scanner sc){
        boolean isValid = true;
        String username = "";

        while(isValid) {
            System.out.println("Nutzernamen eingeben");
            username = sc.nextLine();
            if (EnumUtils.isValidEnumIgnoreCase(TestNutzerTEMP.class, username)) {
                isValid = false;
            } else {
                System.out.println("Ungueltiger Nutzer");
            }
        }
        return username;
    }

    public static void mainWindow(String username) {

        System.out.println("Hallo " + username);

        System.out.println("1. Kalender anzeigen");

        System.out.println("2. Kalender bearbeiten");

        System.out.println("3. Logout");

        System.out.println("4. Beenden");

    }

    public static void subWindowEditCalender() {
        System.out.println("1. Termin erstellen");

        System.out.println("2. Termin löschen");

        System.out.println("3. Termin anpassen");
    }
}
