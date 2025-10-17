import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;



public class AdminController {


    @FXML
    private TableColumn<Car, String> CustomerNameColumn;

    @FXML
    private Button addCarButton;

    @FXML
    private Button addDriverButton;

    @FXML
    private TableColumn<Driver, String> driverCarColumn;

    @FXML
    private TableColumn<Driver, String> driverNameColumn;

    @FXML
    private TableColumn<Driver, Double> driverRevenueColumn;

    @FXML
    private TableView<Driver> driversTable;

    @FXML
    private Button logoutButton;

    @FXML
    private TableColumn<Report, String> reportDetailsColumn;

    @FXML
    private TableColumn<Report, String> reportCustomerColumn;

    @FXML
    private TableColumn<Report, String> reportTypeColumn;

    @FXML
    private TableView<Report> reportsTable;

    @FXML
    private TableColumn<Car,String> ConditionColumn;

    @FXML
    private TableView<Car> carsTable;

    @FXML
    private TableView<Request> requestsTable;

    @FXML
    private TableColumn<Request,Double> CostColumn;

    @FXML
    private TableColumn<Request,String> DriverNameRequestColumn;
    
    @FXML
    private TableColumn<Request,String> CarColumn;

    @FXML
void addCar(ActionEvent event) throws Exception {
    // Prompt for Car Information
    TextInputDialog carDialog = new TextInputDialog();
    carDialog.setTitle("Add Car");
    carDialog.setHeaderText("Enter Car Details");
    
    carDialog.setContentText("Enter Car Name:");
    Optional<String> carName = carDialog.showAndWait();
    
    if (carName.isPresent()) {

        carDialog.setContentText("Enter Car Condition:");
        Optional<String> carCondition = carDialog.showAndWait();

        if (carCondition.isPresent()) {
            try {
                String query = "INSERT INTO cars (car, driver, `condition`) VALUES (?, ?, ?)";
                Connection connection = DatabaseUtil.getConnection();
                PreparedStatement statement = connection.prepareStatement(query);
                statement.setString(1, carName.get());
                statement.setString(2, ""); // Set null if empty
                statement.setString(3, carCondition.get());
                int rowsAffected = statement.executeUpdate();

                if (rowsAffected > 0) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Car added successfully!");
                    loadCars(); // Refresh the cars table
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add car: " + e.getMessage());
            }
        }
    }
}

@FXML
void addDriver(ActionEvent event) throws Exception {
    // Prompt for Driver Information
    TextInputDialog driverDialog = new TextInputDialog();
    driverDialog.setTitle("Add Driver");
    driverDialog.setHeaderText("Enter Driver Details");

    driverDialog.setContentText("Enter Driver Name:");
    Optional<String> driverName = driverDialog.showAndWait();

    if (driverName.isPresent()) {
        driverDialog.setContentText("Enter Car Name (or leave blank if no car assigned):");
        Optional<String> carName = driverDialog.showAndWait();

        try {
            String query = "INSERT INTO drivers (driver, car) VALUES (?, ?)";
            String query2 = "UPDATE cars SET driver = ? WHERE car = ?";
            Connection connection = DatabaseUtil.getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, driverName.get());
            statement.setString(2, carName.orElse(null)); // Set null if empty
            PreparedStatement statement2 = connection.prepareStatement(query2);
            statement2.setString(1, driverName.get());
            statement2.setString(2, carName.orElse(null));
            int rowsAffected = statement.executeUpdate();
            int rowsAffected2 = statement2.executeUpdate();

            if (rowsAffected > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Driver added successfully!");
                loadDrivers(); // Refresh the drivers table
            }
            if(rowsAffected2>0){
                showAlert(Alert.AlertType.INFORMATION, "Success", "Driver added successfully!");
                loadDrivers();
            }
        } catch (SQLException e) {
            System.out.println(e);
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add driver: " + e.getMessage());
        }
    }
}

@FXML
void loadRequests() {
    ObservableList<Request> requests = FXCollections.observableArrayList();
    try (Connection conn = DatabaseUtil.getConnection()) {
        String query = """
            SELECT drivers.driver, drivers.car, cars.condition
            FROM drivers
            JOIN cars ON drivers.car = cars.car
            WHERE drivers.status = 'unavailable';
        """;
        PreparedStatement ps = conn.prepareStatement(query);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            String driver = rs.getString("driver");
            String car = rs.getString("car");
            String condition = rs.getString("condition");
            double cost = 10.0; // Example fixed cost

            requests.add(new Request(car, driver, cost, condition));
        }

        // Set the table's items
        requestsTable.setItems(requests);
    } catch (Exception e) {
        e.printStackTrace();
    }
}



@FXML
void loadDrivers() {
    System.out.println("loadDriver");

    // Retrieve the current items from the driversTable
    ObservableList<Driver> existingDrivers = driversTable.getItems();

    try (Connection conn = DatabaseUtil.getConnection()) {
        String query = "SELECT * FROM drivers";
        PreparedStatement ps = conn.prepareStatement(query);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            // Get the driver name from the ResultSet
            String driverName = rs.getString("driver");

            // Check if the driver is already in the list
            boolean alreadyExists = existingDrivers.stream()
                .anyMatch(driver -> driver.getName().equals(driverName));

            if (!alreadyExists) {
                System.out.println(driverName);
                existingDrivers.add(new Driver(
                        driverName,
                        rs.getString("car"),
                        rs.getDouble("revenue")
                ));
            }
        }

        // Update the driversTable with the combined list
        driversTable.setItems(existingDrivers);
    } catch (Exception e) {
        e.printStackTrace();
    }
}


@FXML
void loadCars() {
    System.out.println("loadCars");

    ObservableList<Driver> existingDrivers = driversTable.getItems();

    try (Connection conn = DatabaseUtil.getConnection()) {
        String query = "SELECT * FROM cars WHERE driver = ?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setString(1, "");
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            // Get the driver name from the ResultSet
            String driverName = rs.getString("driver");

            // Check if the driver is already in the list
            boolean alreadyExists = existingDrivers.stream()
                .anyMatch(driver -> driver.getName().equals(driverName));

            if (!alreadyExists) {
                System.out.println(driverName);
                existingDrivers.add(new Driver(
                        driverName,
                        rs.getString("car"),
                        0 // Revenue defaults to 0 for cars without drivers
                ));
            }
        }

        // Update the driversTable with the combined list
        driversTable.setItems(existingDrivers);
    } catch (Exception e) {
        e.printStackTrace();
    }
}


    @FXML
    void loadReports() {
        ObservableList<Report> reports = FXCollections.observableArrayList();
        try (Connection conn = DatabaseUtil.getConnection()) {
            String query = "SELECT u.username AS customer_username, rt.type_name AS report_type, r.report " +
                           "FROM reports r " +
                           "JOIN users u ON r.customer_username = u.username " +
                           "JOIN report_types rt ON r.report_type_id = rt.id";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                reports.add(new Report(rs.getString("customer_username"),
                        rs.getString("report_type"),
                        rs.getString("report")));
            }

            reportsTable.setItems(reports);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void logout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginPage.fxml"));
            Parent loginPage = loader.load();
            Scene scene = new Scene(loginPage);

            // Get the current stage
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Login Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    @FXML
    public void initialize(){
        // Initialize Reports Table
        reportCustomerColumn.setCellValueFactory(new PropertyValueFactory<>("customerUsername"));
        reportTypeColumn.setCellValueFactory(new PropertyValueFactory<>("reportType"));
        reportDetailsColumn.setCellValueFactory(new PropertyValueFactory<>("reportContent"));
        ConditionColumn.setCellValueFactory(new PropertyValueFactory<>("condition"));
        CarColumn.setCellValueFactory(new PropertyValueFactory<>("car"));

        DriverNameRequestColumn.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        CostColumn.setCellValueFactory(new PropertyValueFactory<>("cost"));

        // Initialize Drivers Table
        driverNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        driverCarColumn.setCellValueFactory(new PropertyValueFactory<>("car"));
        driverRevenueColumn.setCellValueFactory(new PropertyValueFactory<>("revenue"));
        

        loadDrivers();
        loadCars();
        loadReports();
        loadRequests();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
