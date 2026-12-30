package checkers.protocol;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameModeTest {

    @Test
    void shouldParseBothModes() {
        assertEquals(GameMode.PVP, GameMode.parse("MODE PVP"));
        assertEquals(GameMode.BOT, GameMode.parse("MODE BOT"));
    }

    @Test
    void shouldIgnoreCaseAndExtraSpaces() {
        assertEquals(GameMode.BOT, GameMode.parse("  mode   bot "));
    }

    @Test
    void shouldParseItsOwnCommand() {
        assertEquals("MODE BOT", GameMode.BOT.toCommand());
        for (GameMode mode : GameMode.values()) {
            assertEquals(mode, GameMode.parse(mode.toCommand()));
        }
    }

    @Test
    void shouldRejectInvalidLines() {
        assertThrows(IllegalArgumentException.class, () -> GameMode.parse(null));
        assertThrows(IllegalArgumentException.class, () -> GameMode.parse(""));
        assertThrows(IllegalArgumentException.class, () -> GameMode.parse("BOT"));
        assertThrows(IllegalArgumentException.class, () -> GameMode.parse("MODE"));
        assertThrows(IllegalArgumentException.class, () -> GameMode.parse("MODE CHESS"));
        assertThrows(IllegalArgumentException.class, () -> GameMode.parse("A3-B4"));
    }
}