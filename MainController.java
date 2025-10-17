import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    @FXML
    private TextField passwordRegister;

    @FXML
    private TextField phoneNumberRegister;

    @FXML
    private Button registerRegister;

    @FXML
    private TextField userNameRegister;

    @FXML
    private Button login;

    @FXML
    private TextField password;

    @FXML
    private Button register;

    @FXML
    private TextField userName;
    
    private List<String> reports = new ArrayList<>();
    private List<String> bookings = new ArrayList<>();

    @FXML
    void goToRegisterPage(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("RegisterPage.fxml"));
            Parent registerPageRoot = loader.load();

            Stage stage = (Stage) register.getScene().getWindow();

            Scene scene = new Scene(registerPageRoot);

            stage.setScene(scene);
            stage.setTitle("Register Page");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleRegister(ActionEvent event) throws Exception {
        String user = userNameRegister.getText();
        String phone = phoneNumberRegister.getText();
        String pass = passwordRegister.getText();
        
        // Generate salt and hash the password
        String salt = SecurityUtils.generateSalt();
        String hashedPassword = SecurityUtils.hashPassword(pass, salt);

        // Register user with hashed password and salt
        if (DatabaseUtil.registerUser(user, hashedPassword, phone, "customer", salt)) {
            System.out.println("User registered successfully!");
            Stage stage = (Stage) userNameRegister.getScene().getWindow();
            goToLoginPage(event, stage);
        } else {
            System.out.println("Registration failed. User might already exist.");
        }
    }

    @FXML
    void handleLogin(ActionEvent event) throws Exception {
        String user = userName.getText();
        String pass = password.getText();
        
        // Validate credentials
        if (DatabaseUtil.validateLogin(user, pass)) {
            try {
                // Check user role
                String role = getRoleFromDB(user);
                if ("admin".equals(role)) {
                    goToAdminPage(event);
                } else if ("customer".equals(role)) {
                    goToCustomerPage(event);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Invalid username or password!");
        }
    }

    private String getRoleFromDB(String username) throws Exception {
        String query = "SELECT role, password, salt FROM users WHERE username = ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String storedSalt = rs.getString("salt");
                String storedPassword = rs.getString("password");

                // Hash the entered password with the stored salt
                String hashedPassword = SecurityUtils.hashPassword(password.getText(), storedSalt);

                if (hashedPassword.equals(storedPassword)) {
                    return rs.getString("role");
                }
            }
        }
        return null; // User not found
    }

    // This method will go to the Admin Page
    private void goToAdminPage(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AdminPage.fxml"));
            Parent adminPageRoot = loader.load();
            Scene scene = new Scene(adminPageRoot);
            // Get the current stage (window)
            Stage stage = (Stage) login.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Admin Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // This method will go to the Customer Page
    private void goToCustomerPage(ActionEvent event) {
        try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerPage.fxml"));
        Parent customerPageRoot = loader.load();


        CustomerController customerCon = loader.getController();


        customerCon.saveUserName(userName.getText());

        // Set up the scene
        Scene scene = new Scene(customerPageRoot);
        Stage stage = (Stage) login.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle("Customer Page");
        stage.show();
    } catch (IOException e) {
        e.printStackTrace();
    }
    }

        @FXML
    private Button book;


    @FXML
    private TextArea report;

    @FXML
    private Button submitReport;

    //customer page
    @FXML
    void submitReport(ActionEvent event) {
        String reportText = report.getText();
        if (reportText.isEmpty()) {
            System.out.println("Report is empty!");
        } else {
            reports.add(reportText);
            System.out.println("Report submitted: " + reportText);
            report.clear(); // Clear the textarea
        }
    }
    // Customer: Book a Trip
    @FXML
    void bookTrip(ActionEvent event) {
        // Simulating booking
        bookings.add("Trip booked successfully!");
        System.out.println("Trip booked!");
    }

    
    @FXML
    private Button logout;

    @FXML
    void Logout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginPage.fxml"));
            Parent LoginPage = loader.load();
            Scene scene = new Scene(LoginPage);
            // Get the current stage (window)
            Stage stage = (Stage) logout.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Customer Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void goToLoginPage(ActionEvent event, Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginPage.fxml")); // or AdminPage.fxml
        Scene scene = new Scene(loader.load());
        stage.setScene(scene);
        stage.setTitle("Public Transportation System");
        stage.show();
    }
}
