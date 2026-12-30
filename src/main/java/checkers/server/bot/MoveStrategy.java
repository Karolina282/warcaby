package checkers.server.bot;

import checkers.model.Move;

import java.util.List;

/**
 * Wzorzec Strategy: sposób, w jaki bot wybiera ruch spośród legalnych ruchów.
 */
public interface MoveStrategy {

    /** Wybiera jeden ruch z niepustej listy legalnych ruchów. */
    Move chooseMove(List<Move> legalMoves);
}