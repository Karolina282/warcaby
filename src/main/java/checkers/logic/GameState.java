package checkers.logic;

import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

/**
 * Wzorzec State: stan gry decyduje, czy ruch jest teraz możliwy
 * i jaki stan będzie następny
 * Gra przechodzi przez stany:
 * WhiteTurnState -> BlackTurnState -> WhiteTurnState -> ... -> FinishedState
 */
public interface GameState {

    /** Obsługuje próbę ruchu gracza w tym stanie gry */
    MoveResult makeMove(Game game, Color player, Move move);

    /** Gracz, który ma teraz ruch, albo null, jeśli gra jest zakończona */
    Color getCurrentPlayer();

    boolean isFinished();
}
