import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class CustomerController {
    private String Username;
    public void saveUserName(String UserName){
        this.Username = UserName;
        System.out.println(Username);
    }

    @FXML
    private ComboBox<String> availableCars;

    @FXML
    private Button bookCarButton;

    @FXML
    private Label bookingStatusLabel;

    @FXML
    private Button logoutButton;

    @FXML
    private TextArea reportDetails;

    @FXML
    private TableColumn<Report, String> reportDetailsColumn;

    @FXML
    private ComboBox<String> reportType;

    @FXML
    private TableColumn<Report, String> reportTypeColumn;

    @FXML
    private TableView<Report> reportsTable;

    @FXML
    private Button submitReportButton;

    @FXML
    void bookCar(ActionEvent event) {
        String selectedCar = availableCars.getValue();

        if (selectedCar == null) {
            System.out.println("Please select a car to book.");
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            String query = "UPDATE drivers SET status = 'unavailable', revenue = revenue + 10 WHERE driver = ? AND status = 'available'";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, selectedCar.split("\\s-\\s")[0]);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Car booked successfully.");
            } else {
                System.out.println("Car is not available for booking.");
            }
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
void submitReport(ActionEvent event) {
    String selectedType = reportType.getValue();
    String report = reportDetails.getText();

    // Check if the fields are empty or not selected
    if (selectedType == null || report.isEmpty()) {
        System.out.println("Please fill in all fields.");
        return;
    }

    // Sanitize inputs to prevent SQL injection and unwanted characters
    selectedType = sanitizeInput(selectedType);
    report = sanitizeInput(report);

    try (Connection conn = DatabaseUtil.getConnection()) {
        String query = "INSERT INTO reports (customer_username, report_type_id, report) VALUES (?, (SELECT id FROM report_types WHERE type_name = ?), ?)";
        PreparedStatement ps = conn.prepareStatement(query);
        
        System.out.println(Username);
        ps.setString(1, this.Username); // Replace with logged-in username
        ps.setString(2, selectedType);  // Insert sanitized type
        ps.setString(3, report);        // Insert sanitized report details

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println("Report submitted successfully.");
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private String sanitizeInput(String input) {
    if (input == null) {
        return "";
    }
    return input.replaceAll("[^a-zA-Z0-9 ]", "").trim(); // Allows only alphanumeric and spaces
}

    @FXML
    void loadAvailableCars() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String query = "SELECT * FROM drivers WHERE status = 'available'";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            System.out.println(rs);
            availableCars.getItems().clear();
            while (rs.next()) {
                //System.out.println(rs.getString("driver"));
                availableCars.getItems().add(rs.getString("driver") + " - " +rs.getString("car"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize(){
        reportType.getItems().addAll("complaint", "lost and found");
        loadAvailableCars();
    }

}