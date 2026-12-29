package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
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

    @Override
    public List<Move> simpleMoves(Board board, Position from, Color player) {
        return new ArrayList<>();
    }

    @Override
    public List<CaptureStep> captureSteps(Board board, Position from, Color player, Set<Position> alreadyCaptured) {
        return new ArrayList<>();
    }
}
