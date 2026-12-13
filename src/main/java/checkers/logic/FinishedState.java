package checkers.logic;

import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

/**
 * Stan gry: gra zakończona
 * Żaden ruch nie jest już możliwy
 */
public class FinishedState implements GameState {

    @Override
    public MoveResult makeMove(Game game, Color player, Move move) {
        return MoveResult.invalid("Gra jest zakończona");
    }

    @Override
    public Color getCurrentPlayer() {
        return null;
    }

    @Override
    public boolean isFinished() {
        return true;
    }
}
