import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginPage extends Application {
    private Stage stage;
    public LoginPage(Stage stage){
        this.stage = stage;
    }
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginPage.fxml")); // or AdminPage.fxml
        Scene scene = new Scene(loader.load());
        stage.setScene(scene);
        stage.setTitle("Public Transportation System");
        stage.show();
    }
}
