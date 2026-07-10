package image_filter.ui;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.Pane;

public class FileMenuView {
    private MenuBar menuBar;
    private MenuItem openItem;
    private MenuItem saveItem;
    private MenuItem saveAsItem;
    private MenuItem exitItem;

    FileMenuView(Pane pane) {
        initializeMenu();
        pane.getChildren().add(menuBar);
    }

    private void initializeMenu() {
        menuBar = new MenuBar();
        Menu menu = new Menu("File");
        openItem = new MenuItem("Open");
        saveItem = new MenuItem("Save");
        saveAsItem = new MenuItem("Save As");
        exitItem = new MenuItem("Exit");
        menu.getItems().addAll(openItem, saveItem, saveAsItem, exitItem);
        menuBar.getMenus().add(menu);
    }

    public void setDisabled(boolean disabled) {
        menuBar.setDisable(disabled);
    }

    public void setOpenItemAction(Runnable action) {
        openItem.setOnAction(e -> action.run());
    }

    public void setSaveItemAction(Runnable action) {
        saveItem.setOnAction(e -> action.run());
    }

    public void setSaveAsItemAction(Runnable action) {
        saveAsItem.setOnAction(e -> action.run());
    }

    public void setExitItemAction(Runnable action) {
        exitItem.setOnAction(e -> action.run());
    }
}
