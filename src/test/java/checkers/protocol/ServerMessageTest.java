package checkers.protocol;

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
}