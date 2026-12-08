package checkers.model;

/**
 * Tworzy planszę z rozstawieniem początkowym
 * Białe stoją w rzędach 1-3 (wiersze 0-2), czarne w rzędach 6-8 (wiersze 5-7),
 * tylko na ciemnych polach
 * Każdy gracz ma 12 pionów
 */
public class BoardFactory {

    public static Board create() {
        Board board = new Board();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Position position = new Position(row, col);
                if (!position.isDark()) {
                    continue;
                }
                if (row <= 2) {
                    board.placePiece(position, new Piece(Color.WHITE));
                } else if (row >= 5) {
                    board.placePiece(position, new Piece(Color.BLACK));
                }
            }
        }
        return board;
    }
}
