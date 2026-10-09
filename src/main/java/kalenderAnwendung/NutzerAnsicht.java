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

        System.out.println("1. Kalender bearbeiten"); //Nicht nur Kalender bearbeiten, sondern auch Kalender anzeigen

        System.out.println("2. Nutzer wechseln"); //eher Logout/Abmelden nennen, da man ja quasi eine Person simuliert

        System.out.println("3. Anwendung beenden");
        //Hinweis, dass nur die Zahl gewünscht ist, andernfalls die Namen ebenfalls als switch
        //bsp. 1. Kalender ansehen; 2. Kalender bearbeiten; 3. Abmelden; 4. Beenden
    }

    public static void subWindowEditCalender() {
        System.out.println("1. Termin erstellen");

        System.out.println("2. Termin löschen");

        System.out.println("3. Termin anpassen");
    }
}
