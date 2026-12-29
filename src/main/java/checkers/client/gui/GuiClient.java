package checkers.client.gui;

import javax.swing.SwingUtilities;

/**
 * Punkt startowy klienta z interfejsem graficznym
 */
public class GuiClient {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameFrame frame = new GameFrame();
            frame.showStartScreen();
            frame.setVisible(true);
        });
    }
}
