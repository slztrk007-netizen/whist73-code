package whist.model;

/** Table positions in clockwise order. North-South and East-West are partners. */
public enum Seat {
    NORTH('N'), EAST('E'), SOUTH('S'), WEST('W');

    private final char code;

    Seat(char code) { this.code = code; }

    public char getCode() { return code; }

    /** The next seat clockwise. */
    public Seat next() { return values()[(ordinal() + 1) % 4]; }

    public Seat partner() { return values()[(ordinal() + 2) % 4]; }

    public Partnership partnership() {
        return (this == NORTH || this == SOUTH) ? Partnership.NORTH_SOUTH : Partnership.EAST_WEST;
    }

    public String displayName() {
        String n = name().toLowerCase();
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }
}
