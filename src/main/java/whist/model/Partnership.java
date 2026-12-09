package whist.model;

/** The two teams in four-player whist. */
public enum Partnership {
    NORTH_SOUTH("North-South"), EAST_WEST("East-West");

    private final String label;

    Partnership(String label) { this.label = label; }

    public String getLabel() { return label; }

    public Partnership opponent() { return this == NORTH_SOUTH ? EAST_WEST : NORTH_SOUTH; }
}
