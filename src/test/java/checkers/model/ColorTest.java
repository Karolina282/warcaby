package checkers.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ColorTest {

    @Test
    void forwardDirection() {
        assertEquals(1, Color.WHITE.getForwardDirection());
        assertEquals(-1, Color.BLACK.getForwardDirection());
    }

    @Test
    void opposite() {
        assertEquals(Color.BLACK, Color.WHITE.opposite());
        assertEquals(Color.WHITE, Color.BLACK.opposite());
    }
}
