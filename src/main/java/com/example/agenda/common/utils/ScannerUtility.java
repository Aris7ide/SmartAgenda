package com.example.agenda.common.utils;

import java.util.Scanner;

public class ScannerUtility {
    private static final Scanner scanner = new Scanner(System.in);

    private ScannerUtility() {}

    public static String readString(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {return input;}
            System.err.println("Cannot be left blank");
        }
    }

    public static int readInt(String message) {
        while (true) {
            System.out.print(message);
            int input = scanner.nextInt();
            if (input < 0 || input > 9999) {return input;}
            System.err.println("Needs to be a valid number");
        }
    }

    public static String readYorN(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();
            if (input.equalsIgnoreCase("Y") || input.equalsIgnoreCase("N")) {return input;}
            System.err.println("Needs to be Y or N");
        }
    }
}
