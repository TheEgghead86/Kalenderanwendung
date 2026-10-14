package kalenderAnwendung;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Terminerstellung {
    /*
    * Erstellungsmenue
    * */
    public void erstellungsmenue(){
        boolean create = false;
        Scanner sc = new Scanner(System.in);

        String titel = null;
        LocalDateTime begin = null;
        LocalDateTime end = null;
        List<String> teilnehmer = new ArrayList<>();

        while(!create){
            System.out.println("""
                    ===Terminerstellung===
                    1. Titel
                    2. Zeitpunkt
                    3. Teilnehmer
                    4. Speichern/Beenden
                    """);
            String userInput = sc.nextLine();
            switch(userInput){
                case "1":
                    titel = titel(sc);
                    break;
                case "2":
                    //String zeitpunktString = zeitpunkt();
                    break;
                case "3" :
                    //teilnehmer = teilnehmer();
                    break;
                case "4":
                    //beenden();
                default:
                    //System.out.println("Bitte gib nur Zahlen von 1-4 ein.");
            }
        }
    }
    public String titel(Scanner sc){
        boolean accaptable = false;
        String titel = "";
        while(!accaptable) {
            System.out.print("Gib einen Titel des Termins ein: ");
            String input = sc.nextLine();
            if (!input.isEmpty()){
                titel = input;
                accaptable = true;
            }else{
                System.out.println("Es muss ein Titel geben.");
            }
        }
        return titel;
    }

    public String zeitpunkt(Scanner sc){
        String dateAsString = "";
        boolean accaptable = false;
        while(!accaptable){

        }
        return dateAsString;
    }
}
