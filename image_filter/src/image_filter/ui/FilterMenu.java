package image_filter.ui;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.List;

public class FilterMenu {
    private final VBox filterManagmentPane;
    private List<String> filterOptions;
    private ComboBox<String> filterComboBox;
    private final Button addFilterButton;
    private final Button applyFilterButton;
    private final Button resetPipeButton;

    public FilterMenu(Pane pane) {
        filterManagmentPane = new VBox();
        filterManagmentPane.setSpacing(10);
        filterManagmentPane.setTranslateY(470);
        filterManagmentPane.setTranslateX(740);
        setFilters();
        showFilterOptions();
        addFilterButton = new Button("Add Selected Filter");
        applyFilterButton = new Button("Apply Pipeline");
        resetPipeButton = new Button("Reset");
        filterManagmentPane.getChildren().addAll(filterComboBox,addFilterButton,applyFilterButton,resetPipeButton);
        pane.getChildren().add(filterManagmentPane);
    }

    private void setFilters() {
        filterOptions = new ArrayList<>();
        filterOptions.add("Invert");
        filterOptions.add("Grayscale");
        filterOptions.add("Gaussian-blur");
        filterOptions.add("Red");
        filterOptions.add("Transparency");
    }

    private void showFilterOptions() {
        filterComboBox = new ComboBox<>();
        for (String filterOption : this.filterOptions) {
            filterComboBox.getItems().add(filterOption);
        }
    }

    public void setDisabled(boolean disabled) {
        filterComboBox.setDisable(disabled);
        addFilterButton.setDisable(disabled);
        applyFilterButton.setDisable(disabled);
        resetPipeButton.setDisable(disabled);
    }

    public String getSelectedFilter() {
        return filterComboBox.getValue();
    }

    public void setAddButtonAction(Runnable action) {
        addFilterButton.setOnAction(e -> action.run());
    }

    public void setApplyButtonAction(Runnable action) {
        applyFilterButton.setOnAction(e -> action.run());
    }

    public void setResetButtonAction(Runnable action) {
        resetPipeButton.setOnAction(e -> action.run());
    }
}
