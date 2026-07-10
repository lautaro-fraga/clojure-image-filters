package image_filter.ui;

import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.embed.swing.SwingFXUtils;
import java.awt.image.BufferedImage;

public class AppImageView {
    private final double BUTTON_MARGIN = 30;
    private final double IMAGE_SECTION_HEIGHT = 770;
    private final double IMAGE_SECTION_WIDTH = 740;
    private final Pane imgPane;

    AppImageView(Pane pane) {
        imgPane = new Pane();
        pane.getChildren().add(imgPane);
    }

    public void showImage(BufferedImage image) {
        imgPane.getChildren().clear();
        ImageView imageView = new ImageView(SwingFXUtils.toFXImage(image, null));
        double width = image.getWidth();
        double height = image.getHeight();
        double scale = Math.min(700.0 / width, 700.0 / height);
        if (scale < 1) {
            width *= scale;
            height *= scale;
        }
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        imageView.setX((IMAGE_SECTION_WIDTH / 2) - (width / 2));
        imageView.setY(BUTTON_MARGIN + ((IMAGE_SECTION_HEIGHT / 2) - (height / 2)));
        imgPane.setMouseTransparent(true);
        imgPane.getChildren().add(imageView);
    }
}
