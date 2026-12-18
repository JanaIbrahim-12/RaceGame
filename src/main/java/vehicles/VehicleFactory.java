package vehicles;

public final class VehicleFactory {
    private VehicleFactory() {}

    public static Vehicle create(VehicleType type) {
        if (type == null) throw new IllegalArgumentException("type is null");
        return switch (type) {
            case SPORTS_CAR -> new SportsCar();
            case TRUCK -> new Truck();
            case BIKE -> new Bike();
            case SUPERCAR -> new Supercar();
            case MUSCLE_CAR -> new MuscleCar();
            case RALLY_CAR -> new RallyCar();
            case DRIFT_CAR -> new DriftCar();
            case FORMULA_CAR -> new FormulaCar();
            case MONSTER_TRUCK -> new MonsterTruck();
            case ELECTRIC_CAR -> new ElectricCar();
            case STREET_RACER -> new StreetRacer();
            case BUGGY -> new Buggy();
            case GO_KART -> new GoKart();
            case POLICE_CAR -> new PoliceCar();
            case DRAGSTER -> new Dragster();
            case TESLA -> new Tesla();
            case RANGE_ROVER -> new RangeRover();
        };
    }
}
