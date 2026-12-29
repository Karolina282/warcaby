package checkers.client.gui;

import javax.swing.JPanel;
import java.util.function.Consumer;

/**
 * Ekran startowy: wybór trybu gry (z drugim graczem albo z botem)
 * Po wyborze przekazuje "PVP" albo "BOT"
 */
public class StartPanel extends JPanel {

    private Consumer<String> modeListener = null;

    public void setModeListener(Consumer<String> listener) {
        this.modeListener = listener;
    }
}
