package NewsRos.view;

import NewsRos.model.User;
import NewsRos.service.UserService;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;

import java.util.function.Consumer;

public class AuthView {

    private final UserService userService;
    private final Consumer<User> onLoginSuccess;

    public AuthView(UserService userService, Consumer<User> onLoginSuccess) {
        this.userService = userService;
        this.onLoginSuccess = onLoginSuccess;
    }

    public void show() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Вход / Регистрация");
        dialog.initModality(Modality.APPLICATION_MODAL);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab loginTab = new Tab("Вход");
        Tab registerTab = new Tab("Регистрация");
        loginTab.setContent(createLoginPane(dialog));
        registerTab.setContent(createRegistrationPane(tabs, loginTab));
        tabs.getTabs().addAll(loginTab, registerTab);

        dialog.getDialogPane().setContent(tabs);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private Label errorLabel() {
        Label label = new Label();
        label.setTextFill(Color.CRIMSON);
        label.setWrapText(true);
        return label;
    }

    private VBox createLoginPane(Dialog<ButtonType> dialog) {
        VBox pane = new VBox(10);
        pane.setPadding(new Insets(10));
        pane.setPrefWidth(320);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль");

        Label error = errorLabel();
        Button loginButton = new Button("Войти");
        loginButton.setDefaultButton(true);

        loginButton.setOnAction(event -> {
            User user = userService.login(emailField.getText(), passwordField.getText());

            if (user == null) {
                error.setText("Неверный email или пароль.");
                return;
            }
            dialog.close();
            onLoginSuccess.accept(user);
        });

        pane.getChildren().addAll(new Label("Email:"), emailField,
                new Label("Пароль:"), passwordField, error, loginButton);
        return pane;
    }

    private VBox createRegistrationPane(TabPane tabs, Tab loginTab) {
        VBox pane = new VBox(10);
        pane.setPadding(new Insets(10));
        pane.setPrefWidth(320);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль (мин. 8 символов)");

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Подтверждение пароля");

        Label message = errorLabel();
        Button registerButton = new Button("Зарегистрироваться");

        registerButton.setOnAction(event -> {
            if (!passwordField.getText().equals(confirmField.getText())) {
                message.setTextFill(Color.CRIMSON);
                message.setText("Пароли не совпадают.");
                return;
            }
            try {
                userService.register(emailField.getText(), passwordField.getText());
            } catch (IllegalArgumentException e) {
                message.setTextFill(Color.CRIMSON);
                message.setText(e.getMessage());
                return;
            }
            message.setTextFill(Color.GREEN);
            message.setText("Регистрация успешна! Теперь войдите.");
            passwordField.clear();
            confirmField.clear();
            tabs.getSelectionModel().select(loginTab);
        });

        pane.getChildren().addAll(new Label("Email:"), emailField,
                new Label("Пароль:"), passwordField,
                new Label("Подтверждение:"), confirmField, message, registerButton);
        return pane;
    }
}
