package ru.diasoft.io;

import java.util.Scanner;

public class ConsoleInputService implements InputService {

    private final Scanner scanner;

    public ConsoleInputService() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public String readLine() {
        return scanner.nextLine();
    }

    @Override
    public int readInt() {
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.println("Please enter a valid number");
        }

        int number = scanner.nextInt();
        scanner.nextLine();
        return number;
    }
}
