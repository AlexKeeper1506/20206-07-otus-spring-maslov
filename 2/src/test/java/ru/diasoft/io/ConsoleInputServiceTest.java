package ru.diasoft.io;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.Assert.*;

public class ConsoleInputServiceTest {

    private InputStream originalSystemIn;

    @Before
    public void setUp() {
        originalSystemIn = System.in;
    }

    @After
    public void tearDown() {
        System.setIn(originalSystemIn);
    }

    @Test
    public void testReadLine() {
        String input = "John Doe";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        ConsoleInputService inputService = new ConsoleInputService();
        String result = inputService.readLine();

        assertEquals("John Doe", result);
    }

    @Test
    public void testReadLineEmpty() {
        String input = "\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        ConsoleInputService inputService = new ConsoleInputService();
        String result = inputService.readLine();

        assertEquals("", result);
    }

    @Test
    public void testReadLineMultipleLines() {
        String input = "First line\nSecond line\nThird line";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        ConsoleInputService inputService = new ConsoleInputService();

        assertEquals("First line", inputService.readLine());
        assertEquals("Second line", inputService.readLine());
        assertEquals("Third line", inputService.readLine());
    }

    @Test
    public void testReadInt() {
        String input = "42\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        ConsoleInputService inputService = new ConsoleInputService();
        int result = inputService.readInt();

        assertEquals(42, result);
    }

    @Test
    public void testReadIntWithInvalidInput() {
        String input = "invalid\n42\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        ConsoleInputService inputService = new ConsoleInputService();
        int result = inputService.readInt();

        assertEquals(42, result);
    }

    @Test
    public void testReadLineWithSpecialCharacters() {
        String input = "José María\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        ConsoleInputService inputService = new ConsoleInputService();
        String result = inputService.readLine();

        assertEquals("José María", result);
    }
}
