package checkers.protocol;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Piece;
import checkers.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardSerializerTest {

    private final BoardSerializer serializer = new BoardSerializer();

    @Test
    void shouldSerializeAndDeserializeBoardCorrectly() {
        Board board = new Board();
        board.placePiece(Position.parse("A1"), new Piece(Color.WHITE));
        board.placePiece(Position.parse("H8"), new Piece(Color.BLACK));

        String raw = serializer.serialize(board);
        assertEquals(64, raw.length());

        Board restored = serializer.deserialize(raw);
        assertNotNull(restored.getPiece(Position.parse("A1")));
        assertEquals(Color.WHITE, restored.getPiece(Position.parse("A1")).getColor());
        assertNotNull(restored.getPiece(Position.parse("H8")));
        assertEquals(Color.BLACK, restored.getPiece(Position.parse("H8")).getColor());
        assertNull(restored.getPiece(Position.parse("C3")));
    }

    @Test
    void shouldThrowOnInvalidSerializedLength() {
        assertThrows(IllegalArgumentException.class, () -> serializer.deserialize("abc"));
    }
}