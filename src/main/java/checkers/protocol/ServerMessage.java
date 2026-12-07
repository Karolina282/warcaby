package checkers.protocol;

import checkers.model.Color;

/**
 * Reprezentuje pojedynczy komunikat tekstowy przesyłany między serwerem a klientem.
 * Format linii: "TYP treść", np. "WELCOME WHITE" lub "ERROR Nie Twoja tura".
 */
public class ServerMessage {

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