package cl.duoc.corefitness;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 980, 640);
        scene.getStylesheets().add(
                HelloApplication.class.getResource("estilos.css").toExternalForm());
        stage.setTitle("CoreFitness");
        stage.setMinWidth(860);
        stage.setMinHeight(520);
        stage.setScene(scene);
        stage.show();
    }
}
