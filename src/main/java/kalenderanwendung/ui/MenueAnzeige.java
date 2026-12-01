package kalenderanwendung.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MenueAnzeige {

    private static final Logger logger = LoggerFactory.getLogger(UserInterface.class);

    private MenueAnzeige() {
    }

    public static void clearScreen() {
        logger.trace("Konsolenbildschirm geleert.");
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    public static void hauptFenster(String username) {
        clearScreen();
        logger.debug("Hauptmenü geöffnet für Benutzer '{}'.", username);
        System.out.println("=== Kalender Anwendung ===");
        System.out.println("Hallo " + username);
        System.out.println();
        System.out.println("  1. Kalender anzeigen");
        System.out.println("  2. Kalender bearbeiten");
        System.out.println("  3. Logout");
        System.out.println("  4. Kalender als CSV Exportieren");
        System.out.println("  5. Beenden");
        System.out.println();
    }

    public static void kalenderBearbeiten() {
        clearScreen();
        logger.debug("Menü 'Kalender bearbeiten' geöffnet.");
        System.out.println("=== Kalender bearbeiten ===");
        System.out.println();
        System.out.println("  1. Termin erstellen");
        System.out.println("  2. Termin löschen");
        System.out.println("  3. Termin anpassen");
        System.out.println();
    }
}
