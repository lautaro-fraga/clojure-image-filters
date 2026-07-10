package image_filter.ui;

import clojure.java.api.Clojure;
import clojure.lang.IFn;
import javafx.scene.Scene;
import javafx.scene.Cursor;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;
import javafx.concurrent.Task;

public class AppView {
    private IFn openImage;
    private IFn saveImage;
    private IFn processImage;
    private IFn exitApp;
    private File rawFile;
    private File saveFile;
    private String saveFileExtension;
    private BufferedImage image;
    private BufferedImage processedImage;
    private final FileMenuView menuFile;
    private final AppImageView appImageView;
    private final List<String> pipeLineList;
    private final FilterMenu filterMenu;
    private final PipelineView pipelineView;
    private final Stage stage;

    AppView(Pane mainPane, Stage stage) {
        this.stage = stage;
        callClojure();
        appImageView = new AppImageView(mainPane);
        menuFile = new FileMenuView(mainPane);
        setOpenItemAction();
        setSaveAsItemAction();
        setSaveItemAction();
        setExitItemAction();
        pipelineView = new PipelineView(mainPane);
        pipeLineList = new ArrayList<>();
        pipelineView.showPipeline(pipeLineList);
        filterMenu = new FilterMenu(mainPane);
        setFilterButtonActions();
    }

    private void setOpenItemAction() {
        saveFile = null;
        saveFileExtension = null;
        menuFile.setOpenItemAction(() -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Open Image");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg"));
            rawFile = fileChooser.showOpenDialog(null);
            if (rawFile != null) {
                image = (BufferedImage) openImage.invoke(rawFile);;
                processedImage = null;
                appImageView.showImage(image);
            }
        });
    }

    private void setSaveAsItemAction() {
        menuFile.setSaveAsItemAction(this::saveAsAction);
    }

    private void setSaveItemAction() {
        menuFile.setSaveItemAction(() -> {
            if (saveFile == null) {
                saveAsAction();
                return;
            }
            if (!saveFile.exists()) {
                saveAsAction();
            } else {
                executeSave();
            }
        });
    }

    private void setExitItemAction() {
        menuFile.setExitItemAction(() -> exitApp.invoke());
    }

    private void saveAsAction() {
        if (processedImage == null) {
            showAlert(AlertType.WARNING, "Error", "No processed image.");
            return;
        }
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Image");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("All Files", "*"));
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            saveFile = file.getAbsoluteFile();
            saveFileExtension = saveFileExtension(saveFile);
            while (saveFileExtension == null) {
                showAlert(AlertType.WARNING, "Error", "No image extension in file.\n Valid extensions: png, jpg");
                file = fileChooser.showSaveDialog(null);
                saveFile = file.getAbsoluteFile();
                saveFileExtension = saveFileExtension(saveFile);
            }
            executeSave();
        }
    }

    private String saveFileExtension(File file) {
        String filename = file.getAbsolutePath();
        if (filename.endsWith(".png")) {
            return "png";
        } else if (filename.endsWith(".jpg")) {
            return "jpg";
        } else if (filename.endsWith(".jpeg")) {
            return "jpeg";
        }
        return null;
    }

    private void executeSave() {
        try (OutputStream os = new FileOutputStream(saveFile)) {
            saveImage.invoke(processedImage, saveFileExtension, os);
        } catch (Exception e) {
            e.printStackTrace();
            saveFile = null;
            showAlert(AlertType.ERROR, "Image Save Failed", e.getMessage());
        }
    }

    private void showAlert(AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(type == AlertType.ERROR ? "Error" : "Warning");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void callClojure() {
        IFn require = Clojure.var("clojure.core", "require");
        require.invoke(Clojure.read("image-filter.app"));
        openImage = Clojure.var("image-filter.app", "open-image");
        saveImage = Clojure.var("image-filter.app", "save-image");
        processImage = Clojure.var("image-filter.app", "process-image");
        exitApp = Clojure.var("image-filter.app", "exit");
    }

    private void setFilterButtonActions() {
        filterMenu.setAddButtonAction(() -> {
            if (filterMenu.getSelectedFilter() != null) {
                pipeLineList.add(filterMenu.getSelectedFilter());
            }
            pipelineView.showPipeline(pipeLineList);
        });
        filterMenu.setApplyButtonAction(() -> {
            if (pipeLineList.isEmpty()){
                return;
            }
            if (image != null && processedImage == null) {
                processImage(image);
            } else if (processedImage != null) {
                processImage(processedImage);
            }
        });
        filterMenu.setResetButtonAction(() -> {
            pipeLineList.clear();
            pipelineView.showPipeline(pipeLineList);
            appImageView.showImage(image);
            processedImage = null;
            saveFile = null;
        });
    }

    private void processImage(BufferedImage image) {
        Scene scene = stage.getScene();
        filterMenu.setDisabled(true);
        menuFile.setDisabled(true);
        pipelineView.setDisabled(true);
        scene.setCursor(Cursor.WAIT);

        Task<BufferedImage> task = new Task<>() {
            @Override
            protected BufferedImage call() throws Exception {
                return (BufferedImage) processImage.invoke(image, pipeLineList);
            }
        };

        task.setOnSucceeded(e -> {
            processedImage = task.getValue();
            appImageView.showImage(processedImage);
            filterMenu.setDisabled(false);
            menuFile.setDisabled(false);
            pipelineView.setDisabled(false);
            scene.setCursor(Cursor.DEFAULT);
        });

        task.setOnFailed(e -> {
            filterMenu.setDisabled(false);
            menuFile.setDisabled(false);
            pipelineView.setDisabled(false);
            scene.setCursor(Cursor.DEFAULT);

            Throwable ex = task.getException();
            ex.printStackTrace();

            showAlert(
                Alert.AlertType.ERROR,
                "Image Processing Failed",
                ex.getMessage()
            );
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }
}
