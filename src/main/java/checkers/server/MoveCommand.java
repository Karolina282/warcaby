package checkers.server;

import checkers.logic.GameEngine;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

/**
 * Polecenie wykonania ruchu piona przez konkretnego gracza.
 */
public class MoveCommand implements Command {

    private final GameEngine gameEngine;
    private final Color playerColor;
    private final Move move;

    public MoveCommand(GameEngine gameEngine, Color playerColor, Move move) {
        if (gameEngine == null || playerColor == null || move == null) {
            throw new IllegalArgumentException("Argumenty MoveCommand nie mogą być null");
        }
        this.gameEngine = gameEngine;
        this.playerColor = playerColor;
        this.move = move;
    }

    @Override
    public void execute() {
        MoveResult result = gameEngine.makeMove(playerColor, move);
        if (!result.isValid()) {
            throw new IllegalArgumentException(result.getReason());
        }
    }
}