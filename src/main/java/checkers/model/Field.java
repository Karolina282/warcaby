package checkers.model;

/**
 * Jedno pole planszy, zna swoją pozycję i pion, który na nim stoi
 * null jeśli pole jest puste
 */
public class Field {

    private final Position position;
    private Piece piece;

    public Field(Position position) {
        this.position = position;
        this.piece = null;
    }

    public Position getPosition() {
        return position;
    }

    /** Gramy na ciemnych polach */
    public boolean isDark() {
        return position.isDark();
    }

    public boolean isEmpty() {
        return piece == null;
    }

    /** Zwraca pion z pola albo null, jeśli pole jest puste */
    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public void removePiece() {
        this.piece = null;
    }
}
