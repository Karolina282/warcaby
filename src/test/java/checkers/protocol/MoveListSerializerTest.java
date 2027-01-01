package checkers.protocol;

import checkers.model.Move;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveListSerializerTest {

    private final MoveListSerializer serializer = new MoveListSerializer();

    @Test
    void shouldSerializeMoves() {
        List<Move> moves = List.of(Move.parse("A3-B4"), Move.parse("C3-E5-G7"));

        assertEquals("A3-B4;C3-E5-G7", serializer.serialize(moves));
    }

    @Test
    void shouldDeserializeMoves() {
        List<Move> moves = serializer.deserialize("A3-B4;C3-E5-G7");

        assertEquals(List.of(Move.parse("A3-B4"), Move.parse("C3-E5-G7")), moves);
    }

    @Test
    void shouldHandleEmptyList() {
        assertEquals("", serializer.serialize(List.of()));
        assertEquals(List.of(), serializer.deserialize(""));
    }

    @Test
    void shouldSurviveSendingInMessage() {
        List<Move> moves = List.of(Move.parse("A3-B4"), Move.parse("C3-E5-G7"));

        String line = ServerMessage.moves(serializer.serialize(moves)).toString();
        ServerMessage received = ServerMessage.parse(line);

        assertEquals(MessageType.MOVES, received.getType());
        assertEquals(moves, serializer.deserialize(received.getPayload()));
    }

    @Test
    void shouldRejectNullAndInvalidText() {
        assertThrows(IllegalArgumentException.class, () -> serializer.serialize(null));
        assertThrows(IllegalArgumentException.class, () -> serializer.deserialize(null));
        assertThrows(IllegalArgumentException.class, () -> serializer.deserialize("A3-B4;abc"));
    }
}