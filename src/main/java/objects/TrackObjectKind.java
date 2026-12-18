package objects;

public enum TrackObjectKind {
    OBSTACLE("Obstacle", "Costs you speed and knocks you off line. Heavy vehicles shrug it off."),
    BOOST("Boost pad", "Two seconds of extra top speed and acceleration."),
    OIL("Oil spill", "You lose steering for about a second and slide straight on.");

    private final String display;
    private final String description;
    TrackObjectKind(String display, String description) { this.display = display; this.description = description; }
    public String display() { return display; }
    public String description() { return description; }
}
