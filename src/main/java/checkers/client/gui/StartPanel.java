package checkers.client.gui;

import checkers.protocol.GameMode;

import javax.swing.JPanel;
import java.util.function.Consumer;

/**
 * Ekran startowy: wybór trybu gry (z drugim graczem albo z botem)
 * Po wyborze przekazuje GameMode.PVP albo GameMode.BOT
 * GuiController wysyła serwerowi mode.toCommand(), np. "MODE BOT"
 */
public class StartPanel extends JPanel {

    private Consumer<GameMode> modeListener = null;

    public void setModeListener(Consumer<GameMode> listener) {
        this.modeListener = listener;
    }
}