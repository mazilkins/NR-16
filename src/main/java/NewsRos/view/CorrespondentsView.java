package NewsRos.view;

import NewsRos.model.Correspondent;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class CorrespondentsView {

    private final List<Correspondent> correspondents;

    public CorrespondentsView(List<Correspondent> correspondents) {
        this.correspondents = correspondents;
    }

    public VBox getView() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        view.getChildren().add(new Label("Корреспонденты:"));

        for (Correspondent c : correspondents) {
            ImageView image = new ImageView(c.getPhoto());
            image.setFitWidth(60);
            image.setFitHeight(60);

            Label bio = new Label(c.getBio());
            bio.setWrapText(true);

            HBox row = new HBox(15, image, new VBox(4, new Label(c.getName()), bio));
            row.setPadding(new Insets(5));
            view.getChildren().add(row);
        }
        return view;
    }
}
