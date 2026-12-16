package checkers.client;

import checkers.model.Move;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleInputTest {

    private final ConsoleInput consoleInput = new ConsoleInput();

    @Test
    void shouldParseValidMoveInput() {
        Move move = consoleInput.parseMove("c3-d4");
        assertEquals("C3-D4", move.toString());
    }

    @Test
    void shouldRejectInvalidMoveInput() {
        assertThrows(IllegalArgumentException.class, () -> consoleInput.parseMove("C3"));
        assertThrows(IllegalArgumentException.class, () -> consoleInput.parseMove(""));
    }

    @Test
    void shouldDetectQuitCommand() {
        assertTrue(consoleInput.isQuitCommand("quit"));
        assertTrue(consoleInput.isQuitCommand(" RESIGN "));
        assertFalse(consoleInput.isQuitCommand("exit"));
        assertFalse(consoleInput.isQuitCommand("A3-B4"));
    }
}