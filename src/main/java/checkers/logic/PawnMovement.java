package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Ruch zwykłego piona: o jedno pole po przekątnej do przodu,
 * bicie przez przeskoczenie sąsiedniego piona przeciwnika do przodu lub do tyłu
 */
public class PawnMovement implements PieceMovement {

    @Override
    public List<Move> simpleMoves(Board board, Position from, Color player) {
        return new ArrayList<>();
    }

    @Override
    public List<CaptureStep> captureSteps(Board board, Position from, Color player, Set<Position> alreadyCaptured) {
        return new ArrayList<>();
    }
}
