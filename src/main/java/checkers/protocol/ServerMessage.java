package checkers.protocol;

import checkers.logic.GameEndReason;
import checkers.model.Color;

/**
 * Reprezentuje pojedynczy komunikat tekstowy przesyłany między serwerem a klientem.
 * Format linii: "TYP treść", np. "WELCOME WHITE" lub "ERROR Nie Twoja tura".
 */
public class ServerMessage {

    /** Wynik w komunikacie GAME_OVER, gdy nikt nie wygrał. */
    public static final String DRAW = "DRAW";

    private final MessageType type;
    private final String payload;

    /**
     * payload - to nasza akcja -np. "C3-D4" albo nie twoja tura
     * @param type
     * @param payload
     */
    public ServerMessage(MessageType type, String payload) {
        if (type == null) {
            throw new IllegalArgumentException("Typ komunikatu nie może być null");
        }
        this.type = type;
        this.payload = (payload == null) ? "" : payload;
    }

    /** Tworzy komunikat powitalny z przypisanym kolorem gracza ("WELCOME WHITE"). */
    public static ServerMessage welcome(Color color) {
        if (color == null) {
            throw new IllegalArgumentException("Kolor gracza nie może być null");
        }
        return new ServerMessage(MessageType.WELCOME, color.name());
    }

    /** Tworzy komunikat z listą legalnych ruchów gracza ("MOVES A3-B4;C3-D4"). */
    public static ServerMessage moves(String serializedMoves) {
        return new ServerMessage(MessageType.MOVES, serializedMoves);
    }

    /**
     * Tworzy komunikat o końcu gry, np. "GAME_OVER WHITE RESIGNATION"
     * albo "GAME_OVER DRAW DRAW_REPETITION". Przy remisie winner jest równy null.
     */
    public static ServerMessage gameOver(Color winner, GameEndReason reason) {
        if (reason == null) {
            throw new IllegalArgumentException("Powód końca gry nie może być null");
        }
        if ((winner == null) != reason.isDraw()) {
            throw new IllegalArgumentException("Zwycięzca nie pasuje do powodu końca gry: " + reason);
        }
        String result = (winner == null) ? DRAW : winner.name();
        return new ServerMessage(MessageType.GAME_OVER, result + " " + reason.name());
    }

    /** Parsuje surową linię tekstu odebraną z gniazda sieciowego. */
    public static ServerMessage parse(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new IllegalArgumentException("Pusty komunikat");
        }
        String trimmed = line.trim();
        int spaceIdx = trimmed.indexOf(' ');
        if (spaceIdx == -1) {
            return new ServerMessage(MessageType.valueOf(trimmed.toUpperCase()), "");
        }
        String typePart = trimmed.substring(0, spaceIdx).toUpperCase();
        String payloadPart = trimmed.substring(spaceIdx + 1).trim();
        return new ServerMessage(MessageType.valueOf(typePart), payloadPart);
    }

    public MessageType getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    /** Zwraca gotową linię do wysłania przez PrintWriter, np. "WELCOME WHITE". */
    @Override
    public String toString() {
        if (payload.isEmpty()) {
            return type.name();
        }
        return type.name() + " " + payload;
    }
}