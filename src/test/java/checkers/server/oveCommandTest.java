package checkers.server;

import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveCommandTest {

    @Test
    void shouldExecuteValidMoveOnEngine() {
        FakeGameEngine engine = new FakeGameEngine();
        Move move = Move.parse("A3-B4");

        new MoveCommand(engine, Color.WHITE, move).execute();

        assertEquals(Color.WHITE, engine.lastPlayer);
        assertEquals(move, engine.lastMove);
    }

    @Test
    void shouldThrowReasonWhenMoveIsInvalid() {
        FakeGameEngine engine = new FakeGameEngine();
        engine.nextResult = MoveResult.invalid("Pole docelowe jest zajęte");

        MoveCommand command = new MoveCommand(engine, Color.BLACK, Move.parse("C6-D5"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, command::execute);
        assertEquals("Pole docelowe jest zajęte", ex.getMessage());
    }

    @Test
    void shouldRejectNullArguments() {
        FakeGameEngine engine = new FakeGameEngine();
        Move move = Move.parse("A3-B4");

        assertThrows(IllegalArgumentException.class, () -> new MoveCommand(null, Color.WHITE, move));
        assertThrows(IllegalArgumentException.class, () -> new MoveCommand(engine, null, move));
        assertThrows(IllegalArgumentException.class, () -> new MoveCommand(engine, Color.WHITE, null));
    }
}