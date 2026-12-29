package checkers.client.gui;

import checkers.model.Position;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

/**
 * Widok planszy: rysuje pola i piony, podświetla możliwe ruchy
 * i zgłasza kliknięcia w pola
 * Nie zna zasad gry ani serwera:
 * o tym, co zrobić z kliknięciem, decyduje GuiController
 */
public class BoardPanel extends JPanel {

    /** Odbiorca kliknięć w pola planszy */
    public interface FieldClickListener {
        void onFieldClicked(Position position);
    }

    private String boardText = "";
    private List<Position> highlighted = new ArrayList<>();
    private Position selected = null;
    private FieldClickListener clickListener = null;

    /** Ustawia planszę do narysowania, w formacie z BoardSerializer */
    public void setBoard(String boardText) {
        this.boardText = boardText;
        repaint();
    }

    /** Pola do podświetlenia, np. możliwe pola docelowe wybranego piona */
    public void setHighlightedFields(List<Position> fields) {
        this.highlighted = new ArrayList<>(fields);
        repaint();
    }

    /** Pole wybranego piona albo null, gdy nic nie jest wybrane */
    public void setSelectedField(Position position) {
        this.selected = position;
        repaint();
    }

    public void setFieldClickListener(FieldClickListener listener) {
        this.clickListener = listener;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}
