package checkers.logic;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Move;
import checkers.model.Piece;
import checkers.model.Position;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Szuka wszystkich bić jednej bierki, także wielokrotnych.
 * Z pojedynczych skoków (CaptureStep) rekurencyjnie składa całe ścieżki.
 * Nie wybiera bicia maksymalnego, tym zajmuje się ClassicRules.
 */
public class CaptureFinder {

    /**
     * Zwraca wszystkie pełne bicia bierki z podanego pola, czyli takie, których nie da się już przedłużyć.
     * Kluczem jest ruch (ścieżka), a wartością pola zbitych bierek w kolejności skoków.
     * Nie zmienia planszy. Pusta mapa oznacza, że bierka nie ma bicia.
     */
    public Map<Move, List<Position>> findCaptures(Board board, Position from) {
        Piece piece = board.getPiece(from);
        if (piece == null) {
            throw new IllegalArgumentException("Na polu " + from + " nie ma bierki");
        }
        // Bijąca bierka opuszcza pole startowe, więc może przez nie przejść albo na nie wrócić.
        Board boardWithoutPiece = board.copy();
        boardWithoutPiece.removePiece(from);

        List<Position> path = new ArrayList<>();
        path.add(from);
        Map<Move, List<Position>> captures = new LinkedHashMap<>();
        search(boardWithoutPiece, PieceMovement.forPiece(piece), piece.getColor(),
                path, new LinkedHashSet<>(), captures);
        return captures;
    }

    /** Próbuje przedłużyć ścieżkę o każdy możliwy skok. Gdy się nie da, zapisuje ją jako gotowe bicie. */
    private void search(Board board, PieceMovement movement, Color player, List<Position> path,
                        Set<Position> captured, Map<Move, List<Position>> captures) {
        Position current = path.get(path.size() - 1);
        List<CaptureStep> steps = movement.captureSteps(board, current, player, captured);

        if (steps.isEmpty()) {
            if (!captured.isEmpty()) {
                captures.put(new Move(path), List.copyOf(captured));
            }
            return;
        }
        for (CaptureStep step : steps) {
            path.add(step.getLanding());
            captured.add(step.getCaptured());

            search(board, movement, player, path, captured, captures);

            // Cofamy skok, żeby sprawdzić następną możliwość.
            path.remove(path.size() - 1);
            captured.remove(step.getCaptured());
        }
    }
}