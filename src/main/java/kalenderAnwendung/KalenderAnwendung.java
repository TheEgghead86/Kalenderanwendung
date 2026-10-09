package kalenderAnwendung;

import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class KalenderAnwendung {
    public static void main(String[] args) {
            Scanner scanner = new Scanner(System.in);
            NutzerAnsicht nutzerAnsicht = new NutzerAnsicht();
            String username = nutzerAnsicht.userChoice(scanner);
            boolean running = true;

        while (running) {
            nutzerAnsicht.mainWindow(username);

            String input = scanner.nextLine();

            if (input.equals("1")) {
                    nutzerAnsicht.subWindowEditCalender();

                    String subInput = scanner.nextLine();
                    //default Wert, sollte die Eingabe nicht "erkannt" oder korrekt erfolgen
                    switch (subInput) {
                        case "1" -> {
                            System.out.println("Schnittstelle zu UC1");
                        }
                        case "2" -> {
                            System.out.println("Schnittstelle zu UC2");
                        }
                        case "3" -> {
                            System.out.println("Schnittstelle zu UC3");
                        }
                    }
            } else if (input.equals("2")) {
                nutzerAnsicht.userChoice(scanner);

            } else if (input.equals("3")) {
                System.out.println("Anwendung wird beendet");
                running = false;
            }
        }
    }
}
