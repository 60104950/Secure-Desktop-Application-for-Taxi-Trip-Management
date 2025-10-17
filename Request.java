public class Request {
    private final String car;
    private final String driverName;
    private final double cost;
    private final String condition;

    public Request(String car, String driverName, double cost, String condition) {
        this.car = car;
        this.driverName = driverName;
        this.cost = cost;
        this.condition = condition;
    }

    public String getCar() {
        return car;
    }

    public String getDriverName() {
        return driverName;
    }

    public double getCost() {
        return cost;
    }

    public String getCondition() {
        return condition;
    }
}
