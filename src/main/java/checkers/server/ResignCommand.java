package checkers.server;

import checkers.logic.GameEngine;
import checkers.model.Color;

/**
 * Polecenie poddania partii przez gracza.
 */
public class ResignCommand implements Command {

    private final GameEngine gameEngine;
    private final Color playerColor;

    public ResignCommand(GameEngine gameEngine, Color playerColor) {
        if (gameEngine == null || playerColor == null) {
            throw new IllegalArgumentException("Argumenty ResignCommand nie mogą być null");
        }
        this.gameEngine = gameEngine;
        this.playerColor = playerColor;
    }

    @Override
    public void execute() {
        gameEngine.resign(playerColor);
    }
}