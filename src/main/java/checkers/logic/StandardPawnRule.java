package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.Piece;
import checkers.model.Position;

/**
 * Zasady dla zwykłego piona:
 * ruch o jedno pole po przekątnej do przodu albo pojedyncze bicie
 * (do przodu lub do tyłu) przez przeskoczenie piona przeciwnika.
 * Zwraca MoveResult: poprawny ruch, poprawne bicie, ruch niedozwolony
 */
public class StandardPawnRule implements MoveRule {

    @Override
    public MoveResult check(Board board, Move move, Color player) {
        Position from = move.getFrom();
        Position to = move.getTo();

        Piece piece = board.getPiece(from);
        if (piece == null) {
            return MoveResult.invalid("Na polu " + from + " nie ma piona");
        }
        if (piece.getColor() != player) {
            return MoveResult.invalid("To nie jest twój pion");
        }
        if (!board.isEmpty(to)) {
            return MoveResult.invalid("Pole " + to + " jest zajęte");
        }

        int rowDiff = move.getRowDiff();
        int colDiff = move.getColDiff();

        // Zwykły ruch: jedno pole po przekątnej, tylko do przodu.
        if (Math.abs(colDiff) == 1 && rowDiff == player.getForwardDirection()) {
            return MoveResult.ok();
        }

        // Bicie: dwa pola po przekątnej, do przodu albo do tyłu.
        if (Math.abs(colDiff) == 2 && Math.abs(rowDiff) == 2) {
            Position middle = new Position(from.getRow() + rowDiff / 2, from.getCol() + colDiff / 2);
            Piece jumped = board.getPiece(middle);
            if (jumped == null) {
                return MoveResult.invalid("Nie ma czego zbić na polu " + middle);
            }
            if (jumped.getColor() == player) {
                return MoveResult.invalid("Nie można zbić własnego piona");
            }
            return MoveResult.capture(middle);
        }

        return MoveResult.invalid("Niedozwolony ruch: " + move);
    }
}
