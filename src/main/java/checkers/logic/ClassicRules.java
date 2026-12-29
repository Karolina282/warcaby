package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Zasady gry dla iteracji 2. Zastępuje StandardPawnRule z iteracji 1
 *
 * Dla każdego gracza ustala listę dozwolonych ruchów:
 * 1. Najpierw szuka bić (CaptureFinder)
 * 2. Jeśli jest choć jedno bicie, gracz musi bić, i to tak,
 * żeby zbić jak najwięcej pionów
 * 3. Jeśli bić nie ma, dozwolone są zwykłe ruchy
 * piona (PawnMovement) i damki (KingMovement).
 */
public class ClassicRules implements MoveRule {

    /**
     * Wszystkie legalne ruchy gracza
     * Pusta lista oznacza, że gracz jest zablokowany
     */
    public List<Move> getLegalMoves(Board board, Color player) {
        return new ArrayList<>();
    }

    /** Ruch jest poprawny, jeśli jest na liście legalnych ruchów */
    @Override
    public MoveResult check(Board board, Move move, Color player) {
        return MoveResult.invalid("ClassicRules: jeszcze niegotowe");
    }
}
