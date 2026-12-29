
package ui;

import exceptions.InvalidChoiceException;

import java.util.Scanner;

public class ConsoleInputHandler {
    private final Scanner scanner;

    public ConsoleInputHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNextLine()) {
                throw new java.util.NoSuchElementException();
            }

            String line = scanner.nextLine().trim();

            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Нужно ввести целое число. Попробуйте ещё раз.");
            }
        }
    }

    public int readChoice(String prompt, int min, int max) {
        while (true) {
            try {
                int choice = readInt(prompt);

                if (choice < min || choice > max) {
                    throw new InvalidChoiceException(
                            "Допустимые варианты: от " + min
                                    + " до " + max
                                    + ", а введено: " + choice
                    );
                }

                return choice;
            } catch (InvalidChoiceException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
