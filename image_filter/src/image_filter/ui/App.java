package image_filter.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class App extends Application {
    private final double WIDTH = 1000;
    private final double HEIGHT = 800;

    public void start(Stage stage) throws Exception {
        Pane root = new Pane();
        AppView appView = new AppView(root,stage);
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        stage.setScene(scene);
        stage.setTitle("Image Filter");
        stage.show();
    }
}
