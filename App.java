import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;


public class App extends Application{
    public void start(Stage stage) throws Exception {
       LoginPage main = new LoginPage(stage);
        main.start(stage);
    }
    public static void main(String[] args) throws Exception {
        System.out.println("Hello, World!");
        launch(args);
    }
}
