package checkers.logic;

import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

/**
 * Stan gry: ruch białych
 * Po poprawnym ruchu tura przechodzi na czarne
 */
public class WhiteTurnState implements GameState {

    @Override
    public MoveResult makeMove(Game game, Color player, Move move) {
        if (player != Color.WHITE) {
            return MoveResult.invalid("Teraz ruch białych");
        }
        MoveResult result = game.applyMove(player, move);
        if (result.isValid()) {
            game.endTurn(Color.WHITE, new BlackTurnState());
        }
        return result;
    }

    @Override
    public Color getCurrentPlayer() {
        return Color.WHITE;
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}
