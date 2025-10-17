public class Car {
    private String car;
    private String driver;
    private String condition;
    private Double revenue;

    public Car(String car, String driver, String condition) {
        this.car = car;
        this.driver = driver;
        this.condition = condition;
        this.revenue = revenue;
    }

    public String getCar() {
        return car;
    }

    public Double getRevenue() {
        return 0.0;
    }

    public String getDriver() {
        return driver;
    }

    public String getCondition() {
        return condition;
    }
}
