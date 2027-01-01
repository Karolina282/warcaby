package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;
import checkers.model.Position;

import java.util.List;
import java.util.Set;

/**
 * Wzorzec Strategy: sposób poruszania się bierki
 * Pion i damka poruszają się inaczej, więc każde ma własną implementację
 * reszta kodu korzysta z jednego interfejsu.
 *
 * Ustalenie dla bicia wielokrotnego: CaptureFinder pracuje na kopii planszy,
 * z której zdjęto bijącą bierkę z pola startowego
 * Zbite piony zostają na planszy do końca sekwencji (blokują pola), a ich
 * pozycje są w alreadyCaptured
 */
public interface PieceMovement {

    /** Zwykłe ruchy bez bicia z podanego pola */
    List<Move> simpleMoves(Board board, Position from, Color player);

    /**
     * Możliwe pojedyncze skoki z biciem z podanego pola
     * Pomija piony, które w tej sekwencji zostały już zbite
     */
    List<CaptureStep> captureSteps(Board board, Position from, Color player, Set<Position> alreadyCaptured);

    /**
     * Wzorzec Factory: zwraca sposób ruchu odpowiedni dla bierki (pion albo damka)
     */
    static PieceMovement forPiece(Piece piece) {
        if (piece.isKing()) {
            return new KingMovement();
        }
        return new PawnMovement();
    }
}
