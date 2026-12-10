package checkers.server;

import checkers.logic.GameEngine;
import checkers.model.Color;
import checkers.model.Move;

/**
 * Zamienia tekstowe polecenia gracza (np. "A3-B4" lub "QUIT") na obiekty Command.
 */
public class CommandParser {

    private final GameEngine gameEngine;

    public CommandParser(GameEngine gameEngine) {
        if (gameEngine == null) {
            throw new IllegalArgumentException("GameEngine nie może być null");
        }
        this.gameEngine = gameEngine;
    }

    /**
     * Parsuje pojedyncze polecenie tekstowe gracza na odpowiedni obiekt Command.
     */
    public Command parse(Color playerColor, String rawLine) {
        if (playerColor == null) {
            throw new IllegalArgumentException("Kolor gracza nie może być null");
        }
        if (rawLine == null || rawLine.trim().isEmpty()) {
            throw new IllegalArgumentException("Puste polecenie od gracza");
        }

        String trimmed = rawLine.trim();
        if ("QUIT".equalsIgnoreCase(trimmed) || "RESIGN".equalsIgnoreCase(trimmed)) {
            return new ResignCommand(gameEngine, playerColor);
        }

        Move move = Move.parse(trimmed);
        return new MoveCommand(gameEngine, playerColor, move);
    }
}