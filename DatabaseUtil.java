import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseUtil {
    private static final String URL = "jdbc:mysql://localhost:3306/assignment3";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean validateLogin(String username, String enteredPassword) throws Exception {
        String query = "SELECT password, salt FROM users WHERE username = ?";
        try (Connection connection = getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {
    
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
    
            if (rs.next()) {
                String storedHashedPassword = rs.getString("password");
                String salt = rs.getString("salt");
    
                // Hash the entered password with the stored salt
                String hashedEnteredPassword = SecurityUtils.hashPassword(enteredPassword, salt);
    
                return storedHashedPassword.equals(hashedEnteredPassword);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false; // User not found
    }
    
    public static boolean registerUser(String username, String password, String phone, String role, String salt) throws Exception {
    String query = "INSERT INTO users (username, password, phone_number, role, salt) VALUES (?, ?, ?, ?, ?)";
    try (Connection connection = getConnection();
         PreparedStatement stmt = connection.prepareStatement(query)) {
        stmt.setString(1, username);
        stmt.setString(2, password);
        stmt.setString(3, phone);
        stmt.setString(4, role);
        stmt.setString(5, salt);
        int rowsInserted = stmt.executeUpdate();
        return rowsInserted > 0;
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}


    public static boolean registerUser(String username, String password, String phoneNumber, String role) {
        String query = "INSERT INTO users (username, password, phone_number, role) VALUES (?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, phoneNumber);
            stmt.setString(4, role); // Role should be either 'admin' or 'customer'
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
