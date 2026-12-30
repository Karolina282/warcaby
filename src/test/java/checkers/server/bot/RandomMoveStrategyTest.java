package checkers.server.bot;

import checkers.model.Move;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RandomMoveStrategyTest {

    private final List<Move> moves = List.of(
            Move.parse("A3-B4"), Move.parse("C3-D4"), Move.parse("E3-F4"));

    @Test
    void shouldReturnTheOnlyMove() {
        Move onlyMove = Move.parse("A3-B4");

        assertSame(onlyMove, new RandomMoveStrategy().chooseMove(List.of(onlyMove)));
    }

    @Test
    void shouldEventuallyChooseEveryMove() {
        MoveStrategy strategy = new RandomMoveStrategy(new Random(42));
        Set<Move> chosen = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            chosen.add(strategy.chooseMove(moves));
        }

        assertEquals(new HashSet<>(moves), chosen);
    }

    @Test
    void shouldRepeatChoicesForTheSameSeed() {
        MoveStrategy first = new RandomMoveStrategy(new Random(7));
        MoveStrategy second = new RandomMoveStrategy(new Random(7));

        for (int i = 0; i < 20; i++) {
            assertSame(first.chooseMove(moves), second.chooseMove(moves));
        }
    }

    @Test
    void shouldRejectMissingMovesAndNullRandom() {
        MoveStrategy strategy = new RandomMoveStrategy();

        assertThrows(IllegalArgumentException.class, () -> strategy.chooseMove(List.of()));
        assertThrows(IllegalArgumentException.class, () -> strategy.chooseMove(null));
        assertThrows(IllegalArgumentException.class, () -> new RandomMoveStrategy(null));
    }
}