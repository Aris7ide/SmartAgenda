package com.example.agenda.common.utils;

import com.example.agenda.event.model.EventRepetition;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

public class ScannerUtility {
    private static final Scanner scanner = new Scanner(System.in);

    private ScannerUtility() {}

    public static String readString(String message) {
        while (true) {
            System.out.println(message);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {return input;}
            System.err.println("Cannot be left blank");
        }
    }

    public static int readInt(String message) {
        while (true) {
            System.out.println(message);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.err.println("Needs to be a valid number");
            }
        }
    }

    public static String readYorN(String message) {
        while (true) {
            System.out.println(message);
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("Y") || input.equalsIgnoreCase("N")) {return input;}
            System.err.println("Needs to be Y or N");
        }
    }

    public static int readYear() {
        while (true) {
            int year = readInt("Year? YYYY");
            if (year > 1900 && year < 2200) {return year;}
            System.err.println("Needs to be a valid year");
        }
    }

    public static int readMonth() {
        while (true) {
            int month = readInt("Month? MM");
            if (month >=1 && month <= 12) {return month;}
            System.err.println("Needs to be a valid month");
        }
    }

    public static int readDay() {
        while (true) {
            int day = readInt("Day? DD");
            if (day >= 1 && day <= 31) {return day;}
            System.err.println("Needs to be a valid day");
        }
    }

    public static LocalDate readDate() {
        while (true) {
            int year = readYear();
            int month = readMonth();
            int day = readDay();

            try {
                LocalDate date = LocalDate.of(year, month, day);
                if (date.isAfter(LocalDate.now())) {
                    return date;
                }
            } catch (DateTimeException e) {
                // Ask for another date when the day does not exist in that month.
            }

            System.err.println("Needs to be a valid date and not in the past");
        }
    }

    public static LocalDate readDateCompact() {
        while (true) {
            String value = readString("Date? YYYY-MM-DD");
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                System.out.println("Enter a valid date in YYYY-MM-DD format");
            }
        }
    }

    public static Priority readPriority(String message) {
        while (true) {
            System.out.println(message);
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("LOW")
            || input.equalsIgnoreCase("MEDIUM")
            || input.equalsIgnoreCase("HIGH")) {
                return Priority.valueOf(input.toUpperCase(Locale.ROOT));
            }
            System.err.println("Needs to be a valid priority (LOW/MEDIUM/HIGH)");
        }
    }

    public static EventRepetition readEventRepetition(String message) {
        while (true) {
            System.out.println(message);
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("NONE")
                    || input.equalsIgnoreCase("ANUAL")
                    || input.equalsIgnoreCase("CUSTOM")) {
                return EventRepetition.valueOf(input.toUpperCase(Locale.ROOT));
            }
            System.err.println("Needs to be a valid priority (NONE/ANUAL/CUSTOM)");
        }
    }
}
