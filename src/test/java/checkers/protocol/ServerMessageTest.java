package checkers.protocol;

import checkers.logic.GameEndReason;
import checkers.model.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServerMessageTest {

    @Test
    void shouldCreateAndFormatWelcomeMessage() {
        ServerMessage msg = ServerMessage.welcome(Color.WHITE);
        assertEquals(MessageType.WELCOME, msg.getType());
        assertEquals("WHITE", msg.getPayload());
        assertEquals("WELCOME WHITE", msg.toString());
    }

    @Test
    void shouldParseMessageWithPayload() {
        ServerMessage parsed = ServerMessage.parse("ERROR Niepoprawny ruch");
        assertEquals(MessageType.ERROR, parsed.getType());
        assertEquals("Niepoprawny ruch", parsed.getPayload());
    }

    @Test
    void shouldParseMessageWithoutPayload() {
        ServerMessage parsed = ServerMessage.parse("TURN");
        assertEquals(MessageType.TURN, parsed.getType());
        assertEquals("", parsed.getPayload());
    }

    @Test
    void shouldThrowOnInvalidMessageType() {
        assertThrows(IllegalArgumentException.class, () -> ServerMessage.parse("UNKNOWN test"));
        assertThrows(IllegalArgumentException.class, () -> ServerMessage.parse("QUIT"));
    }

    @Test
    void shouldCreateMovesMessage() {
        ServerMessage msg = ServerMessage.moves("A3-B4;C3-D4");
        assertEquals(MessageType.MOVES, msg.getType());
        assertEquals("MOVES A3-B4;C3-D4", msg.toString());
    }

    @Test
    void shouldCreateGameOverMessageWithWinner() {
        ServerMessage msg = ServerMessage.gameOver(Color.WHITE, GameEndReason.NO_LEGAL_MOVES);
        assertEquals("GAME_OVER WHITE NO_LEGAL_MOVES", msg.toString());
    }

    @Test
    void shouldCreateGameOverMessageForDraw() {
        ServerMessage msg = ServerMessage.gameOver(null, GameEndReason.DRAW_REPETITION);
        assertEquals("GAME_OVER DRAW DRAW_REPETITION", msg.toString());
    }

    @Test
    void shouldParseGameOverMessage() {
        ServerMessage parsed = ServerMessage.parse("GAME_OVER BLACK RESIGNATION");
        assertEquals(MessageType.GAME_OVER, parsed.getType());
        assertEquals("BLACK RESIGNATION", parsed.getPayload());
    }

    @Test
    void shouldRejectInconsistentGameOver() {
        assertThrows(IllegalArgumentException.class, () -> ServerMessage.gameOver(Color.WHITE, null));
        assertThrows(IllegalArgumentException.class,
                () -> ServerMessage.gameOver(null, GameEndReason.RESIGNATION));
        assertThrows(IllegalArgumentException.class,
                () -> ServerMessage.gameOver(Color.WHITE, GameEndReason.DRAW_KING_MOVES));
    }
}