package NewsRos.view;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class OwnerView {

    public VBox getView() {
        VBox view = new VBox(10);
        view.setPadding(new Insets(20));
        view.getChildren().addAll(
                new Label("Владелец проекта:"),
                new Label("Мазилкин Данила Сергеевич"),
                new Label("Студент 3 курса, ИСП-31")
        );
        return view;
    }
}
