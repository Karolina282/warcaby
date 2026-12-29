package checkers.client.gui;

import javax.swing.JFrame;

/**
 * Główne okno gry, zawiera ekran startowy oraz planszę z paskiem stanu
 * i przełącza się między nimi
 */
public class GameFrame extends JFrame {

    private final StartPanel startPanel = new StartPanel();
    private final BoardPanel boardPanel = new BoardPanel();
    private final StatusPanel statusPanel = new StatusPanel();

    public GameFrame() {
        super("Warcaby");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public void showStartScreen() {
    }

    public void showGameScreen() {
    }

    public StartPanel getStartPanel() {
        return startPanel;
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    public StatusPanel getStatusPanel() {
        return statusPanel;
    }
}
