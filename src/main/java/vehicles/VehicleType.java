package vehicles;

public enum VehicleType {
    SPORTS_CAR("Sports Car"), TRUCK("Truck"), BIKE("Bike"),
    SUPERCAR("Supercar"), MUSCLE_CAR("Muscle Car"), RALLY_CAR("Rally Car"),
    DRIFT_CAR("Drift Car"), FORMULA_CAR("Formula Car"), MONSTER_TRUCK("Monster Truck"),
    ELECTRIC_CAR("Electric Car"), STREET_RACER("Street Racer"), BUGGY("Buggy"),
    GO_KART("Go-Kart"), POLICE_CAR("Police Car"), DRAGSTER("Dragster"), TESLA("Tesla Car"),
    RANGE_ROVER("Range Rover");

    private final String display;
    VehicleType(String display) { this.display = display; }
    public String display() { return display; }
}
