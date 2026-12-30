package checkers.server.bot;

import checkers.model.Move;

import java.util.List;
import java.util.Random;

/**
 * Wybiera losowy ruch. Każdy legalny ruch ma taką samą szansę.
 */
public class RandomMoveStrategy implements MoveStrategy {

    private final Random random;

    public RandomMoveStrategy() {
        this(new Random());
    }

    /** Konstruktor ułatwiający testowanie: Random z ustalonym ziarnem daje powtarzalne wyniki. */
    public RandomMoveStrategy(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Random nie może być null");
        }
        this.random = random;
    }

    @Override
    public Move chooseMove(List<Move> legalMoves) {
        if (legalMoves == null || legalMoves.isEmpty()) {
            throw new IllegalArgumentException("Brak legalnych ruchów do wyboru");
        }
        return legalMoves.get(random.nextInt(legalMoves.size()));
    }
}