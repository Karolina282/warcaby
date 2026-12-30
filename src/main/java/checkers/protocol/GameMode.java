package checkers.protocol;

/**
 * Tryb gry wybierany przez klienta zaraz po połączeniu z serwerem.
 * Klient wysyła go w pierwszej linii: "MODE PVP" albo "MODE BOT".
 */
public enum GameMode {
    /** Gra z drugim graczem. */
    PVP,
    /** Gra z botem działającym na serwerze. */
    BOT;

    private static final String PREFIX = "MODE";

    /** Zamienia linię od klienta, np. "MODE BOT", na tryb gry. */
    public static GameMode parse(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Brak trybu gry");
        }
        String[] parts = line.trim().split("\\s+");
        if (parts.length == 2 && PREFIX.equalsIgnoreCase(parts[0])) {
            for (GameMode mode : values()) {
                if (mode.name().equalsIgnoreCase(parts[1])) {
                    return mode;
                }
            }
        }
        throw new IllegalArgumentException("Niepoprawny tryb gry, wyślij MODE PVP albo MODE BOT");
    }

    /** Zwraca linię do wysłania na serwer, np. "MODE BOT". */
    public String toCommand() {
        return PREFIX + " " + name();
    }
}