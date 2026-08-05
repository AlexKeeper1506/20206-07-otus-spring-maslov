package ru.diasoft.io;

import org.springframework.stereotype.Service;

import java.io.PrintStream;
import java.util.Scanner;

@Service
public class ConsoleIOService implements IOService {

    private final Scanner scanner;
    private final PrintStream output;

    public ConsoleIOService() {
        this.scanner = new Scanner(System.in);
        this.output = System.out;
    }

    @Override
    public void print(String message) {
        output.print(message);
    }

    @Override
    public void println(String message) {
        output.println(message);
    }

    @Override
    public String readLine() {
        return scanner.nextLine();
    }

    @Override
    public int readInt() {
        while (!scanner.hasNextInt()) {
            scanner.next();
            println("Please enter a valid number.");
        }

        int number = scanner.nextInt();
        scanner.nextLine();
        return number;
    }
}
