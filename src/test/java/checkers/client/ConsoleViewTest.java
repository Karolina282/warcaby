package checkers.client;

import checkers.model.Board;
import checkers.model.Color;
import checkers.model.Piece;
import checkers.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleViewTest {

    private final ConsoleView view = new ConsoleView();

    @Test
    void shouldRenderBoardWithCoordinatesAndPieces() {
        Board board = new Board();
        board.placePiece(Position.parse("A1"), new Piece(Color.WHITE));
        board.placePiece(Position.parse("B8"), new Piece(Color.BLACK));

        String rendered = view.formatBoard(board);
        assertTrue(rendered.contains("A B C D E F G H"));
        assertTrue(rendered.contains("8 |   b"));
        assertTrue(rendered.contains("1 | w"));
    }
}