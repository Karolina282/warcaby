package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveTest {

    @Test
    void parseReadsFromAndTo() {
        Move move = Move.parse("A3-B4");
        assertEquals(Position.parse("A3"), move.getFrom());
        assertEquals(Position.parse("B4"), move.getTo());
    }

    @Test
    void parseAcceptsLowercaseAndSpaces() {
        Move move = Move.parse("  c3-d4 ");
        assertEquals("C3-D4", move.toString());
    }

    @Test
    void parseRejectsWrongFormat() {
        assertThrows(IllegalArgumentException.class, () -> Move.parse("A3B4"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse("A3-"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse("A3-B4-C5"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse("A3-Z9"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse(null));
    }

    @Test
    void differencesBetweenFields() {
        Move move = Move.parse("C3-E5");
        assertEquals(2, move.getRowDiff());
        assertEquals(2, move.getColDiff());

        Move back = Move.parse("D6-C5");
        assertEquals(-1, back.getRowDiff());
        assertEquals(-1, back.getColDiff());
    }
}
