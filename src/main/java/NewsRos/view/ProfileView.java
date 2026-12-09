package NewsRos.view;

import NewsRos.model.User;
import NewsRos.service.UserService;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class ProfileView {

    private final User user;
    private final UserService userService;
    private final Runnable onChanged;
    private final Runnable onLogout;
    private final Consumer<String> showAlert;

    public ProfileView(User user, UserService userService, Runnable onChanged,
                       Runnable onLogout, Consumer<String> showAlert) {
        this.user = user;
        this.userService = userService;
        this.onChanged = onChanged;
        this.onLogout = onLogout;
        this.showAlert = showAlert;
    }

    public VBox getView() {
        VBox profile = new VBox(10);
        profile.setPadding(new Insets(20));

        profile.getChildren().addAll(
                new Label("Профиль: " + user.getEmail()),
                new Label("Подписка: " + (user.isSubscribed() ? "активна" : "отсутствует")),
                new Label("Роль: " + (user.isAdmin() ? "администратор" : "пользователь"))
        );

        // Оплата здесь имитируется (учебный проект): подписка просто включается в БД.
        if (user.isSubscribed()) {
            Button cancel = new Button("Отменить подписку");
            cancel.setOnAction(e -> {
                userService.setSubscribed(user, false);
                showAlert.accept("Подписка отменена.");
                onChanged.run();
            });
            profile.getChildren().add(cancel);
        } else {
            Button subscribe = new Button("Оформить подписку (99 $/мес., демо)");
            subscribe.setOnAction(e -> {
                userService.setSubscribed(user, true);
                showAlert.accept("Подписка оформлена!");
                onChanged.run();
            });
            profile.getChildren().add(subscribe);
        }

        Button logout = new Button("Выйти");
        logout.setOnAction(e -> onLogout.run());
        profile.getChildren().add(logout);

        return profile;
    }
}
