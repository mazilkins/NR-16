package NewsRos;

import NewsRos.model.*;
import NewsRos.service.*;
import NewsRos.view.*;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    private final ObservableList<NewsPost> newsPosts = FXCollections.observableArrayList();
    private final ObservableList<Correspondent> correspondents = FXCollections.observableArrayList();
    private final ObservableList<Sponsor> sponsors = FXCollections.observableArrayList();
    private final ObservableList<Advertisement> advertisements = FXCollections.observableArrayList();

    private final NewsService newsService = new NewsService();
    private final CommentService commentService = new CommentService();
    private final UserService userService = new UserService();
    private final AdService adService = new AdService();
    private final ThemeManager themeManager = new ThemeManager();

    private User currentUser;
    private BorderPane mainLayout;
    private HBox topPanel;
    private VBox contentArea;
    private VBox navMenuContainer;
    private VBox adPanel;
    private Button authButton;
    private Button themeButton;

    @Override
    public void start(Stage stage) {
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            Platform.runLater(() -> showAlert("Ошибка: " + error.getMessage()));
        });

        try {
            initData();
        } catch (RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Не удалось запустить приложение:\n" + e.getMessage()).showAndWait();
            Platform.exit();
            return;
        }

        stage.setTitle("NewsRos.ru – Новостной канал");

        mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(10));

        topPanel = createTopPanel();
        mainLayout.setTop(topPanel);
        BorderPane.setMargin(topPanel, new Insets(0, 0, 10, 0));

        navMenuContainer = new VBox();
        mainLayout.setLeft(navMenuContainer);
        BorderPane.setMargin(navMenuContainer, new Insets(0, 10, 0, 0));

        contentArea = new VBox(15);
        contentArea.setPadding(new Insets(10));
        ScrollPane scroll = new ScrollPane(contentArea);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        mainLayout.setCenter(scroll);

        adPanel = new VBox(10);
        adPanel.setPadding(new Insets(5));
        adPanel.setMinWidth(160);
        mainLayout.setRight(adPanel);
        BorderPane.setMargin(adPanel, new Insets(0, 0, 0, 10));
        advertisements.addListener((ListChangeListener<Advertisement>) c -> refreshAdPanel());

        refreshNavMenu();
        refreshAdPanel();
        applyTheme();

        stage.setScene(new Scene(mainLayout, 1100, 700));
        stage.show();

        showHomeView();
    }

    @Override
    public void stop() {
        DatabaseConnection.close();
    }


    private void initData() {
        userService.ensureDefaultAdmin();

        correspondents.add(new Correspondent("Сагдиев Борат",
                "Опытный казахстанский журналист, освещает политические события.",
                createColoredImage("СБ", Color.DARKBLUE)));
        correspondents.add(new Correspondent("Петрович Михаил",
                "Специалист по культуре и искусству.",
                createColoredImage("ПМ", Color.DARKGREEN)));
        correspondents.add(new Correspondent("Мартынов Елесей",
                "Спортивный обозреватель.",
                createColoredImage("МЕ", Color.DARKRED)));

        sponsors.add(new Sponsor("ЭТИ СГТУ", "Генеральный спонсор новостей экономики.",
                createColoredImage("ЭТИ", Color.ORANGE)));
        sponsors.add(new Sponsor("ООО Рай", "Финансовый партнёр.",
                createColoredImage("Рай", Color.CYAN)));

        advertisements.addAll(adService.getAll());
        if (advertisements.isEmpty()) {
            adService.add("", "https://example.com", "ЭТИ СГТУ");
            adService.add("", "https://example.org", "ООО Рай");
            advertisements.addAll(adService.getAll());
        }

        newsPosts.addAll(newsService.getAllNews());
        if (newsPosts.isEmpty()) {
            newsService.addNews("Запуск нового сервиса", "Подробности о запуске...", "Сагдиев Борат", false);
            newsService.addNews("Культурный фестиваль", "В минувшие выходные...", "Петрович Михаил", false);
            newsService.addNews("Спортивный матч", "Сборная одержала победу...", "Мартынов Елесей", false);
            newsService.addNews("Эксклюзив: интервью с министром",
                    "Полная версия интервью доступна только подписчикам.", "Сагдиев Борат", true);
            newsService.addNews("Закрытый показ мод", "Видео с места события.", "Петрович Михаил", true);
            newsPosts.addAll(newsService.getAllNews());
        }
    }

    private Image createColoredImage(String text, Color color) {
        int size = 60;
        Canvas canvas = new Canvas(size, size);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(color);
        gc.fillRect(0, 0, size, size);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(text, size / 2.0, size / 2.0);

        return canvas.snapshot(null, new WritableImage(size, size));
    }

    private HBox createTopPanel() {
        HBox top = new HBox(10);
        top.setPadding(new Insets(8, 12, 8, 12));
        top.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("NewsRos.ru");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        logo.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        themeButton = new Button();
        themeButton.setOnAction(e -> {
            themeManager.toggle();
            applyTheme();
            refreshNavMenu();
        });

        authButton = new Button("Войти");
        authButton.setOnAction(e -> showAuthDialog());

        top.getChildren().addAll(logo, spacer, themeButton, authButton);
        return top;
    }

    private void applyTheme() {
        mainLayout.setStyle(themeManager.getRootStyle());
        topPanel.setStyle("-fx-background-color: " + themeManager.getTopBarColor() + "; -fx-background-radius: 6;");
        navMenuContainer.setStyle("-fx-background-color: " + themeManager.getMenuColor() + "; -fx-background-radius: 6;");
        themeButton.setText(themeManager.isDarkMode() ? "Светлая тема" : "Тёмная тема");
    }

    private void refreshNavMenu() {
        VBox menu = new VBox(10);
        menu.setPadding(new Insets(10));
        menu.setMinWidth(160);

        menu.getChildren().addAll(
                navButton("Главная", this::showHomeView),
                navButton("Свежие новости", this::showNewsListView),
                navButton("Спонсоры", this::showSponsorsView),
                navButton("Корреспонденты", this::showCorrespondentsView),
                navButton("Владелец", this::showOwnerView)
        );

        if (currentUser != null && currentUser.isAdmin()) {
            menu.getChildren().add(navButton("Управление", this::showAdminPanel));
        }

        navMenuContainer.getChildren().setAll(menu);
    }

    private Button navButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> action.run());
        return button;
    }

    private void refreshAdPanel() {
        Label title = new Label("Реклама");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        adPanel.getChildren().setAll(title);

        for (Advertisement ad : advertisements) {
            VBox item = new VBox(4);

            if (ad.getImageUrl() != null && !ad.getImageUrl().isBlank()) {
                try {
                    ImageView view = new ImageView(new Image(ad.getImageUrl(), 140, 0, true, true, true));
                    item.getChildren().add(view);
                } catch (IllegalArgumentException ignored) {
                }
            }

            String name = ad.getSponsorName().isBlank() ? "Баннер" : ad.getSponsorName();
            Hyperlink link = new Hyperlink(name);
            link.setTooltip(new Tooltip(ad.getLink()));
            link.setOnAction(e -> getHostServices().showDocument(ad.getLink()));
            item.getChildren().add(link);

            adPanel.getChildren().add(item);
        }
    }

    private void setContent(Node node) {
        contentArea.getChildren().setAll(node);
    }

    private void showHomeView() {
        setContent(new HomeView(newsPosts, this::showNewsListView, this::showNewsDetail).getView());
    }

    private void showNewsListView() {
        setContent(new NewsListView(newsPosts, this::showNewsDetail, this::showAlert).getView());
    }

    private void showNewsDetail(NewsPost post) {
        boolean hasAccess = !post.isPremium()
                || (currentUser != null && (currentUser.isSubscribed() || currentUser.isAdmin()));

        if (!hasAccess) {
            showPremiumDialog();
            return;
        }

        setContent(new NewsDetailView(post, currentUser, commentService,
                this::showNewsListView, this::showAlert).getView());
    }

    private void showPremiumDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Доступ ограничен");
        alert.setHeaderText("Это премиум-контент.");
        alert.setContentText("Для просмотра необходима подписка. Оформить сейчас?");

        ButtonType subscribe = new ButtonType("Оформить подписку");
        ButtonType cancel = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(subscribe, cancel);

        alert.showAndWait().ifPresent(response -> {
            if (response == subscribe) {
                if (currentUser == null) {
                    showAuthDialog();
                } else {
                    showProfileView();
                }
            }
        });
    }

    private void showSponsorsView() {
        setContent(new SponsorsView(sponsors).getView());
    }

    private void showCorrespondentsView() {
        setContent(new CorrespondentsView(correspondents).getView());
    }

    private void showOwnerView() {
        setContent(new OwnerView().getView());
    }

    private void showAuthDialog() {
        if (currentUser != null) {
            showProfileView();
            return;
        }

        new AuthView(userService, user -> {
            currentUser = user;
            updateTopButton();
            refreshNavMenu();
            showHomeView();
        }).show();
    }

    private void showProfileView() {
        if (currentUser == null) return;

        setContent(new ProfileView(currentUser, userService,
                this::showProfileView,
                () -> {
                    currentUser = null;
                    updateTopButton();
                    refreshNavMenu();
                    showHomeView();
                },
                this::showAlert).getView());
    }

    private void showAdminPanel() {
        if (currentUser == null || !currentUser.isAdmin()) {
            showAlert("Доступ запрещён.");
            return;
        }
        setContent(new AdminView(newsPosts, advertisements, sponsors,
                newsService, adService, this::showAlert, this::confirm).getView());
    }

    private void updateTopButton() {
        authButton.setText(currentUser == null ? "Войти" : "Профиль");
    }

    private void showAlert(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
