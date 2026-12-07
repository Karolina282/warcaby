package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FieldTest {

    @Test
    void newFieldIsEmpty() {
        Field field = new Field(Position.parse("A1"));
        assertTrue(field.isEmpty());
        assertNull(field.getPiece());
    }

    @Test
    void setAndRemovePiece() {
        Field field = new Field(Position.parse("A1"));
        Piece piece = new Piece(Color.WHITE);

        field.setPiece(piece);
        assertFalse(field.isEmpty());
        assertEquals(piece, field.getPiece());

        field.removePiece();
        assertTrue(field.isEmpty());
    }

    @Test
    void fieldKnowsPositionAndColor() {
        Field dark = new Field(Position.parse("A1"));
        Field light = new Field(Position.parse("B1"));

        assertEquals(Position.parse("A1"), dark.getPosition());
        assertTrue(dark.isDark());
        assertFalse(light.isDark());
    }
}
