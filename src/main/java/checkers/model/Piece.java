package checkers.model;

/**
 * Bierka jednego z graczy: zwykły pion albo damka
 * Pion zostaje damką (promote) jeśli zakończy ruch na ostatnim rzędzie po
 * stronie przeciwnika
 * 
 */
public class Piece {

    private final Color color;
    private PieceType type;

    /** Tworzy zwykłego piona */
    public Piece(Color color) {
        this(color, PieceType.MAN);
    }

    /** Tworzy bierkę podanego typu, np. damkę */
    public Piece(Color color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    public Color getColor() {
        return color;
    }

    public PieceType getType() {
        return type;
    }

    /** Czy ta bierka jest damką? */
    public boolean isKing() {
        return type == PieceType.KING;
    }

    /** Zamiana piona w damkę */
    public void promote() {
        this.type = PieceType.KING;
    }
}
