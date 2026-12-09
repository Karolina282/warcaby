package checkers.server;

import checkers.model.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResignCommandTest {

    @Test
    void shouldCallResignForGivenPlayer() {
        FakeGameEngine engine = new FakeGameEngine();

        new ResignCommand(engine, Color.BLACK).execute();

        assertEquals(Color.BLACK, engine.resignedPlayer);
    }

    @Test
    void shouldRejectNullArguments() {
        FakeGameEngine engine = new FakeGameEngine();

        assertThrows(IllegalArgumentException.class, () -> new ResignCommand(null, Color.WHITE));
        assertThrows(IllegalArgumentException.class, () -> new ResignCommand(engine, null));
    }
}