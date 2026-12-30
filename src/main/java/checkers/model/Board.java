package checkers.model;

/**
 * Plansza 8x8 złożona z pól
 * Plansza tylko przechowuje piony i je przestawia
 * Nie sprawdza zasad gry, to robi logika gry (reguły ruchu)
 */
public class Board {

    public static final int SIZE = 8;

    private final Field[][] fields = new Field[SIZE][SIZE];

    /** Tworzy pustą planszę */
    public Board() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                fields[row][col] = new Field(new Position(row, col));
            }
        }
    }

    public Field getField(Position position) {
        return fields[position.getRow()][position.getCol()];
    }

    /** Zwraca pion z podanego pola albo null, jeśli pole jest puste */
    public Piece getPiece(Position position) {
        return getField(position).getPiece();
    }

    public boolean isEmpty(Position position) {
        return getField(position).isEmpty();
    }

    /** Stawia pion na polu, piony są na ciemnych polach */
    public void placePiece(Position position, Piece piece) {
        if (!position.isDark()) {
            throw new IllegalArgumentException("Pion może stać tylko na ciemnym polu: " + position);
        }
        getField(position).setPiece(piece);
    }

    public void removePiece(Position position) {
        getField(position).removePiece();
    }

    /** Przestawia pion z jednego pola na drugie */
    public void movePiece(Position from, Position to) {
        Piece piece = getPiece(from);
        if (piece == null) {
            throw new IllegalStateException("Na polu " + from + " nie ma piona");
        }
        removePiece(from);
        placePiece(to, piece);
    }

    /**
     * Tworzy niezależną kopię planszy: nowe pola i nowe piony
     * Zmiany na kopii (np. przy szukaniu bić) nie zmieniają oryginału
     */
    public Board copy() {
        Board copy = new Board();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = fields[row][col].getPiece();
                if (piece != null) {
                    copy.fields[row][col].setPiece(new Piece(piece.getColor(), piece.getType()));
                }
            }
        }
        return copy;
    }

    /**
     * Układ planszy jako tekst z 64 znaków, wiersz po wierszu od A1 do H8:
     * '.' puste pole, 'w' biały pion, 'W' biała damka, 'b' czarny pion, 'B' czarna
     * damka
     * Ten sam układ zawsze daje ten sam tekst, więc DrawDetector może liczyć
     * powtórzenia
     */
    public String toKey() {
        StringBuilder key = new StringBuilder();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = fields[row][col].getPiece();
                if (piece == null) {
                    key.append('.');
                } else {
                    char symbol = piece.getColor() == Color.WHITE ? 'w' : 'b';
                    if (piece.isKing()) {
                        symbol = Character.toUpperCase(symbol);
                    }
                    key.append(symbol);
                }
            }
        }
        return key.toString();
    }

    /** Liczy piony danego koloru */
    public int countPieces(Color color) {
        int count = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = fields[row][col].getPiece();
                if (piece != null && piece.getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }
}
