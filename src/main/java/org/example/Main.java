package org.example;

import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main() {
        Scanner scanner = new Scanner(System.in);
        NutzerAnsicht nutzerAnsicht = new NutzerAnsicht();

        nutzerAnsicht.mainWindow();

        String input = scanner.nextLine();

        if (input.equals("1")) {
            nutzerAnsicht.subWindowEditCalender();

            String subInput = scanner.nextLine();

            switch (subInput) {
                case "1" -> {
                    System.out.println("Test1");
                }
                case "2" -> {
                    System.out.println("Test2");
                }
                case "3" -> {
                    System.out.println("Test3");
                }
            }
        } else if (input.equals("2")) {
            nutzerAnsicht.subWindowChangeUser();

            String subInput = scanner.nextLine();
        }

        scanner.close();
    }
}
