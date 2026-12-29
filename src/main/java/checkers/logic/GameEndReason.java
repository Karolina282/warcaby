package checkers.logic;

/**
 * Powód zakończenia gry
 * Serwer wysyła go graczom razem z wiadomością o końcu gry
 */
public enum GameEndReason {
    ALL_PIECES_CAPTURED("Przeciwnik stracił wszystkie piony"),
    NO_LEGAL_MOVES("Przeciwnik nie ma żadnego legalnego ruchu"),
    RESIGNATION("Przeciwnik się poddał"),
    DRAW_KING_MOVES("Remis: 15 ruchów damek bez bicia i bez ruchu pionem"),
    DRAW_REPETITION("Remis: ten sam układ planszy powtórzył się trzy razy");

    private final String description;

    GameEndReason(String description) {
        this.description = description;
    }

    /** Opis do pokazania graczowi. */
    public String getDescription() {
        return description;
    }

    /** Czy gra skończyła się remisem (bez zwycięzcy). */
    public boolean isDraw() {
        return this == DRAW_KING_MOVES || this == DRAW_REPETITION;
    }
}
