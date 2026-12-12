package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {

        scene = new Scene(loadFXML("primary"), 640, 480);

        stage.setTitle("Tic-Tac-Toe");
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {

        FXMLLoader fxmlLoader =
                new FXMLLoader(App.class.getResource(fxml + ".fxml"));

        return fxmlLoader.load();
    }

    @Override
    public void stop() throws Exception {

        SimpleClient client = SimpleClient.getClient();

        if (client.isConnected()) {
            try {
                client.sendToServer(new GameMessage("DISCONNECT"));
            } finally {
                client.closeConnection();
            }
        }

        super.stop();
    }

    public static void main(String[] args) {
        launch();
    }
}