package tracks;

public enum TrackTheme {
    GREEN_VALLEY("Green Valley", "#3f8f4b", "#3a3d42", "#88e07f", 1),
    DESERT_SPEEDWAY("Desert Speedway", "#d9b36a", "#4a4036", "#e9c46a", 1),
    NEON_CITY("Neon City", "#0e0f1c", "#1d1f2e", "#22d3ee", 3),
    SNOW_MOUNTAIN("Snow Mountain", "#e8eef5", "#59646d", "#bfe3ff", 2),
    INDUSTRIAL_CIRCUIT("Industrial Circuit", "#4a4d52", "#25282c", "#ff7b00", 3),
    MAGMA_RUN("Magma Run", "#1a1112", "#2c282b", "#ff6a1a", 3),
    CORAL_BAY("Coral Bay", "#1fb5c9", "#4b5563", "#ff7f50", 2),
    REDWOOD_PASS("Redwood Pass", "#3b2a1a", "#8a6a44", "#f59e0b", 2);

    private static final TrackTheme[] BY_DIFFICULTY = sortedByDifficulty();

    private static TrackTheme[] sortedByDifficulty() {
        TrackTheme[] all = values();
        java.util.Arrays.sort(all, java.util.Comparator.comparingInt(t -> t.difficulty));
        return all;
    }

    public static TrackTheme[] byDifficulty() { return BY_DIFFICULTY.clone(); }

    public boolean isNight() { return this == NEON_CITY || this == MAGMA_RUN; }

    public final String display;
    public final String grassColor;
    public final String roadColor;
    public final String accentColor;
    public final int difficulty;

    TrackTheme(String display, String grass, String road, String accent, int difficulty) {
        this.display = display; this.grassColor = grass; this.roadColor = road;
        this.accentColor = accent; this.difficulty = difficulty;
    }
}
