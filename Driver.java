public class Driver {
    private String name;
    private String car;
    private double revenue;

    public Driver(String name, String car, double revenue) {
        this.name = name;
        this.car = car;
        this.revenue = revenue;
    }

    public String getName() {
        return name;
    }

    public String getCar() {
        return car;
    }

    public double getRevenue() {
        return revenue;
    }
}
