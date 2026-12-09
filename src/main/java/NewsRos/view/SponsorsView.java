package NewsRos.view;

import NewsRos.model.Sponsor;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class SponsorsView {

    private final List<Sponsor> sponsors;

    public SponsorsView(List<Sponsor> sponsors) {
        this.sponsors = sponsors;
    }

    public VBox getView() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(10));
        view.getChildren().add(new Label("Наши спонсоры:"));

        for (Sponsor s : sponsors) {
            ImageView image = new ImageView(s.getLogo());
            image.setFitWidth(60);
            image.setFitHeight(60);

            Label description = new Label(s.getDescription());
            description.setWrapText(true);

            HBox row = new HBox(15, image, new VBox(4, new Label(s.getName()), description));
            row.setPadding(new Insets(5));
            view.getChildren().add(row);
        }
        return view;
    }
}
