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
 * Ruch zwykłego piona: o jedno pole po przekątnej do przodu,
 * bicie przez przeskoczenie sąsiedniego piona przeciwnika do przodu lub do tyłu
 */
public class PawnMovement implements PieceMovement {

    /** Dwa kierunki w bok: w lewo (-1) i w prawo (+1) */
    private static final int[] SIDES = { -1, 1 };

    @Override
    public List<Move> simpleMoves(Board board, Position from, Color player) {
        List<Move> moves = new ArrayList<>();
        int row = from.getRow() + player.getForwardDirection();
        for (int side : SIDES) {
            int col = from.getCol() + side;
            if (!Position.isOnBoard(row, col)) {
                continue;
            }
            Position to = new Position(row, col);
            if (board.isEmpty(to)) {
                moves.add(new Move(from, to));
            }
        }
        return moves;
    }

    @Override
    public List<CaptureStep> captureSteps(Board board, Position from, Color player, Set<Position> alreadyCaptured) {
        List<CaptureStep> steps = new ArrayList<>();
        for (int rowDir : SIDES) {
            for (int colDir : SIDES) {
                int landingRow = from.getRow() + 2 * rowDir;
                int landingCol = from.getCol() + 2 * colDir;
                if (!Position.isOnBoard(landingRow, landingCol)) {
                    continue;
                }
                Position middle = new Position(from.getRow() + rowDir, from.getCol() + colDir);
                Position landing = new Position(landingRow, landingCol);

                Piece jumped = board.getPiece(middle);
                if (jumped == null || jumped.getColor() == player) {
                    continue;
                }
                if (alreadyCaptured.contains(middle)) {
                    continue;
                }
                if (!board.isEmpty(landing)) {
                    continue;
                }
                steps.add(new CaptureStep(middle, landing));
            }
        }
        return steps;
    }
}
