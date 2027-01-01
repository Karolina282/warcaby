package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;
import checkers.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Ruch damki: o dowolną liczbę wolnych pól po przekątnej, do przodu lub do tyłu
 * Bicie z dowolnej odległości, lądowanie na dowolnym wolnym polu za zbitym
 * pionem
 */
public class KingMovement implements PieceMovement {

    /**
     * Dwa kierunki: -1 i +1
     * Para (wiersz, kolumna) daje 4 przekątne
     */
    private static final int[] SIDES = { -1, 1 };

    @Override
    public List<Move> simpleMoves(Board board, Position from, Color player) {
        List<Move> moves = new ArrayList<>();
        for (int rowDir : SIDES) {
            for (int colDir : SIDES) {
                int row = from.getRow() + rowDir;
                int col = from.getCol() + colDir;
                while (Position.isOnBoard(row, col) && board.isEmpty(new Position(row, col))) {
                    moves.add(new Move(from, new Position(row, col)));
                    row += rowDir;
                    col += colDir;
                }
            }
        }
        return moves;
    }

    @Override
    public List<CaptureStep> captureSteps(Board board, Position from, Color player, Set<Position> alreadyCaptured) {
        List<CaptureStep> steps = new ArrayList<>();
        for (int rowDir : SIDES) {
            for (int colDir : SIDES) {
                // 1. Idź po przekątnej przez wolne pola aż do pierwszej bierki
                int row = from.getRow() + rowDir;
                int col = from.getCol() + colDir;
                while (Position.isOnBoard(row, col) && board.isEmpty(new Position(row, col))) {
                    row += rowDir;
                    col += colDir;
                }
                if (!Position.isOnBoard(row, col)) {
                    continue;
                }

                // 2. Pierwsza bierka na przekątnej: musi to być pion przeciwnika, jeszcze nie
                // zbity
                Position captured = new Position(row, col);
                Piece piece = board.getPiece(captured);
                if (piece.getColor() == player || alreadyCaptured.contains(captured)) {
                    continue;
                }

                // 3. Każde wolne pole za nim jest możliwym lądowaniem, aż do następnej bierki
                row += rowDir;
                col += colDir;
                while (Position.isOnBoard(row, col) && board.isEmpty(new Position(row, col))) {
                    steps.add(new CaptureStep(captured, new Position(row, col)));
                    row += rowDir;
                    col += colDir;
                }
            }
        }
        return steps;
    }
}
