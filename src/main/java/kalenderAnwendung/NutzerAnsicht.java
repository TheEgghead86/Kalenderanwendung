package kalenderAnwendung;
import org.apache.commons.lang3.EnumUtils;

import java.util.Scanner;

public class NutzerAnsicht {

    public String userChoice(Scanner sc){
        boolean isValid = true;
        String username = "";

        while(isValid) {
        System.out.println("Nutzernamen eingeben");
            username = sc.nextLine();
            if (EnumUtils.isValidEnumIgnoreCase(testNutzerTEMP.class, username)) {
                isValid = false;
            } else {
                System.out.println("Ungueltiger Nutzer");
            }
        }
        return username;
    }

    public static void mainWindow(String username) {

        System.out.println("Hallo " + username);

        System.out.println("1. Kalender bearbeiten");

        System.out.println("2. Nutzer wechseln");

        System.out.println("3. Anwendung beenden");

    }

    public static void subWindowEditCalender() {
        System.out.println("1. Termin erstellen");

        System.out.println("2. Termin löschen");

        System.out.println("3. Termin anpassen");
    }
}
