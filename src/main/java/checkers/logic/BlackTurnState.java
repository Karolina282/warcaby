package checkers.logic;

import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

/**
 * Stan gry: ruch czarnych
 * Po poprawnym ruchu tura przechodzi na białe
 */
public class BlackTurnState implements GameState {

    @Override
    public MoveResult makeMove(Game game, Color player, Move move) {
        if (player != Color.BLACK) {
            return MoveResult.invalid("Teraz ruch czarnych");
        }
        MoveResult result = game.applyMove(player, move);
        if (result.isValid()) {
            game.endTurn(Color.BLACK, new WhiteTurnState());
        }
        return result;
    }

    @Override
    public Color getCurrentPlayer() {
        return Color.BLACK;
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}
