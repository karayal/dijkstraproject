package application;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Graph;
import ui.MainView;

import java.io.File;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // look for the data file next to the jar or in resources/
        String path = "resources/gaza_map.txt";
        if (!new File(path).exists()) path = "gaza_map.txt";

        Graph graph = new Graph(path);
        MainView view = new MainView(graph);

        Scene scene = new Scene(view, 900, 680);
        stage.setTitle("Gaza Strip – Dijkstra's Shortest Path");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
