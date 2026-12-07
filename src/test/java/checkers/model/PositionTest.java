package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PositionTest {

    @Test
    void parseReadsColumnAndRow() {
        Position p = Position.parse("C3");
        assertEquals(2, p.getRow());
        assertEquals(2, p.getCol());
    }

    @Test
    void parseAcceptsLowercase() {
        assertEquals(Position.parse("H8"), Position.parse("h8"));
    }

    @Test
    void toStringGivesBackText() {
        assertEquals("C3", Position.parse("C3").toString());
        assertEquals("H8", new Position(7, 7).toString());
    }

    @Test
    void parseRejectsWrongText() {
        assertThrows(IllegalArgumentException.class, () -> Position.parse("I1"));
        assertThrows(IllegalArgumentException.class, () -> Position.parse("A9"));
        assertThrows(IllegalArgumentException.class, () -> Position.parse("A"));
        assertThrows(IllegalArgumentException.class, () -> Position.parse(""));
    }

    @Test
    void constructorRejectsPositionOutsideBoard() {
        assertThrows(IllegalArgumentException.class, () -> new Position(8, 0));
        assertThrows(IllegalArgumentException.class, () -> new Position(0, -1));
    }

    @Test
    void darkFields() {
        assertTrue(Position.parse("A1").isDark());
        assertFalse(Position.parse("B1").isDark());
        assertTrue(Position.parse("B2").isDark());
    }

    @Test
    void samePositionsAreEqual() {
        assertEquals(new Position(2, 3), new Position(2, 3));
    }
}
