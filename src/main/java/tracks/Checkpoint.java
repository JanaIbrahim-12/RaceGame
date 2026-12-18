package tracks;

public class Checkpoint {
    private final int index;
    private final Gate gate;

    public Checkpoint(int index, Gate gate) {
        if (index < 0) throw new IllegalArgumentException("index must be >= 0");
        if (gate == null) throw new IllegalArgumentException("gate is null");
        this.index = index;
        this.gate = gate;
    }

    public int getIndex() { return index; }
    public Gate getGate() { return gate; }
    public boolean intersects(double px, double py, double radius) { return gate.touches(px, py, radius); }
}
