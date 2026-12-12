package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;

/**
 * Wzorzec Strategy: reguła, która sprawdza, czy ruch jest zgodny z zasadami.
 */
public interface MoveRule {

    /**
     * Sprawdza ruch gracza na podanej planszy, Niczego nie zmienia na planszy,
     * tylko zwraca wynik: poprawny ruch, bicie albo odrzucenie z powodem.
     */
    MoveResult check(Board board, Move move, Color player);
}
