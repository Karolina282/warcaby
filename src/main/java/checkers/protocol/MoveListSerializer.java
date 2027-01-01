package checkers.protocol;

import checkers.model.Move;

import java.util.ArrayList;
import java.util.List;

/**
 * Zamienia listę ruchów na tekst przesyłany w komunikacie MOVES oraz odtwarza ją z tekstu.
 * Format: ruchy oddzielone średnikami, np. "A3-B4;C3-E5-G7". Pusta lista to pusty tekst.
 */
public class MoveListSerializer {

    private static final String SEPARATOR = ";";

    /** Zapisuje listę ruchów jako tekst. */
    public String serialize(List<Move> moves) {
        if (moves == null) {
            throw new IllegalArgumentException("Lista ruchów nie może być null");
        }
        List<String> texts = new ArrayList<>();
        for (Move move : moves) {
            texts.add(move.toString());
        }
        return String.join(SEPARATOR, texts);
    }

    /** Odtwarza listę ruchów z tekstu odebranego od serwera. */
    public List<Move> deserialize(String serialized) {
        if (serialized == null) {
            throw new IllegalArgumentException("Zapis listy ruchów nie może być null");
        }
        List<Move> moves = new ArrayList<>();
        if (serialized.isBlank()) {
            return moves;
        }
        for (String text : serialized.split(SEPARATOR)) {
            moves.add(Move.parse(text));
        }
        return moves;
    }
}