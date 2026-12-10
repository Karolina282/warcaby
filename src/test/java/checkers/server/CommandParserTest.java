package checkers.server;

import checkers.model.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommandParserTest {

    private final CommandParser parser = new CommandParser(new FakeGameEngine());

    @Test
    void shouldCreateMoveCommandForValidInput() {
        assertInstanceOf(MoveCommand.class, parser.parse(Color.WHITE, "A3-B4"));
        assertInstanceOf(MoveCommand.class, parser.parse(Color.BLACK, "c6-d5"));
    }

    @Test
    void shouldCreateResignCommandForQuitInput() {
        assertInstanceOf(ResignCommand.class, parser.parse(Color.WHITE, "QUIT"));
        assertInstanceOf(ResignCommand.class, parser.parse(Color.BLACK, "resign"));
    }

    @Test
    void shouldThrowOnInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(Color.WHITE, ""));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(Color.WHITE, "Z9-A1"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(Color.WHITE, "MOVE A3-B4"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(null, "A3-B4"));
    }
}