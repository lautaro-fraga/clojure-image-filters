package image_filter.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import java.util.List;

public class PipelineView {
    private final VBox pipelinePane;
    private final ListView<Pane> pipeListView;

    public PipelineView(Pane pane) {
        pipelinePane = new VBox();
        pipelinePane.setSpacing(5);
        pipelinePane.setTranslateX(740);
        pipelinePane.setTranslateY(30);
        pipeListView = new ListView<>();
        addTitle();
        pipelinePane.getChildren().add(pipeListView);
        pane.getChildren().addAll(pipelinePane);
    }

    public void setDisabled(boolean disabled) {
        pipelinePane.setDisable(disabled);
    }

    public void showPipeline(List<String> filters) {
        pipeListView.getItems().clear();
        for (int i = 0; i < filters.size(); i++) {
            int filterIndex = i;
            Label label = new Label((i + 1) + ". " + filters.get(i));
            label.setTranslateY(2.5);
            Button deleteButton = new Button("X");
            deleteButton.setOnAction(e -> {
                filters.remove(filterIndex);
                showPipeline(filters);
            });
            deleteButton.setTranslateX(210);
            Pane row = new Pane(label, deleteButton);
            pipeListView.getItems().add(row);
        }
    }

    private void addTitle() {
        Text title = new Text("Filter Pipeline");
        pipelinePane.getChildren().add(title);
    }
}
