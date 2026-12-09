package NewsRos.view;

import NewsRos.model.Advertisement;
import NewsRos.model.NewsPost;
import NewsRos.model.Sponsor;
import NewsRos.service.AdService;
import NewsRos.service.NewsService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class AdminView {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final ObservableList<NewsPost> newsPosts;
    private final ObservableList<Advertisement> advertisements;
    private final ObservableList<Sponsor> sponsors;
    private final NewsService newsService;
    private final AdService adService;
    private final Consumer<String> showAlert;
    private final Predicate<String> confirm;

    public AdminView(ObservableList<NewsPost> newsPosts,
                     ObservableList<Advertisement> advertisements,
                     ObservableList<Sponsor> sponsors,
                     NewsService newsService,
                     AdService adService,
                     Consumer<String> showAlert,
                     Predicate<String> confirm) {
        this.newsPosts = newsPosts;
        this.advertisements = advertisements;
        this.sponsors = sponsors;
        this.newsService = newsService;
        this.adService = adService;
        this.showAlert = showAlert;
        this.confirm = confirm;
    }

    public TabPane getView() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().add(new Tab("Новости", createNewsPanel()));
        tabs.getTabs().add(new Tab("Реклама", createAdPanel()));
        return tabs;
    }

    private VBox createNewsPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));

        TableView<NewsPost> table = new TableView<>(newsPosts);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(250);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<NewsPost, String> titleCol = new TableColumn<>("Заголовок");
        titleCol.setCellValueFactory(d -> d.getValue().titleProperty());

        TableColumn<NewsPost, String> authorCol = new TableColumn<>("Автор");
        authorCol.setCellValueFactory(d -> d.getValue().authorProperty());

        TableColumn<NewsPost, String> dateCol = new TableColumn<>("Дата");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPublished().format(FMT)));

        TableColumn<NewsPost, String> accessCol = new TableColumn<>("Доступ");
        accessCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isPremium() ? "Премиум" : "Свободный"));

        TableColumn<NewsPost, Void> deleteCol = new TableColumn<>("Действие");
        deleteCol.setCellFactory(col -> new TableCell<NewsPost, Void>() {
            private final Button button = new Button("Удалить");

            {
                button.setOnAction(e -> {
                    NewsPost post = getTableRow() == null ? null : getTableRow().getItem();
                    if (post == null) return;
                    if (!confirm.test("Удалить новость «" + post.getTitle() + "» вместе с комментариями?")) return;
                    newsService.deleteNews(post.getId());
                    newsPosts.remove(post);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : button);
            }
        });

        table.getColumns().addAll(titleCol, authorCol, dateCol, accessCol, deleteCol);

        TextField titleField = new TextField();
        titleField.setPromptText("Заголовок");

        TextArea contentField = new TextArea();
        contentField.setPromptText("Содержание");
        contentField.setPrefRowCount(3);
        contentField.setWrapText(true);

        TextField authorField = new TextField();
        authorField.setPromptText("Автор");

        CheckBox premiumBox = new CheckBox("Премиум-контент");
        Button addButton = new Button("Добавить новость");

        addButton.setOnAction(e -> {
            String title = titleField.getText().trim();
            String content = contentField.getText().trim();
            String author = authorField.getText().trim();

            if (title.isEmpty() || author.isEmpty()) {
                showAlert.accept("Заголовок и автор не могут быть пустыми.");
                return;
            }

            NewsPost post = newsService.addNews(title, content, author, premiumBox.isSelected());
            newsPosts.add(0, post);   // самые свежие — в начале

            titleField.clear();
            contentField.clear();
            authorField.clear();
            premiumBox.setSelected(false);
        });

        panel.getChildren().addAll(new Label("Управление новостями"), table,
                titleField, contentField, authorField, premiumBox, addButton);
        return panel;
    }

    private VBox createAdPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));

        TableView<Advertisement> table = new TableView<>(advertisements);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(250);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Advertisement, String> sponsorCol = new TableColumn<>("Спонсор");
        sponsorCol.setCellValueFactory(d -> d.getValue().sponsorNameProperty());

        TableColumn<Advertisement, String> linkCol = new TableColumn<>("Ссылка");
        linkCol.setCellValueFactory(d -> d.getValue().linkProperty());

        TableColumn<Advertisement, Void> deleteCol = new TableColumn<>("Действие");
        deleteCol.setCellFactory(col -> new TableCell<Advertisement, Void>() {
            private final Button button = new Button("Удалить");

            {
                button.setOnAction(e -> {
                    Advertisement ad = getTableRow() == null ? null : getTableRow().getItem();
                    if (ad == null) return;
                    adService.delete(ad.getId());
                    advertisements.remove(ad);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : button);
            }
        });

        table.getColumns().addAll(sponsorCol, linkCol, deleteCol);

        ComboBox<String> sponsorBox = new ComboBox<>();
        sponsorBox.setPromptText("Спонсор");
        sponsors.forEach(s -> sponsorBox.getItems().add(s.getName()));
        sponsorBox.setMaxWidth(Double.MAX_VALUE);

        TextField urlField = new TextField();
        urlField.setPromptText("URL изображения (необязательно)");

        TextField linkField = new TextField();
        linkField.setPromptText("Рекламная ссылка (https://...)");

        Button addButton = new Button("Добавить рекламу");
        addButton.setOnAction(e -> {
            String link = linkField.getText().trim();

            if (!link.startsWith("http://") && !link.startsWith("https://")) {
                showAlert.accept("Ссылка должна начинаться с http:// или https://");
                return;
            }
            if (sponsorBox.getValue() == null) {
                showAlert.accept("Выберите спонсора.");
                return;
            }

            advertisements.add(adService.add(urlField.getText().trim(), link, sponsorBox.getValue()));
            urlField.clear();
            linkField.clear();
            sponsorBox.setValue(null);
        });

        panel.getChildren().addAll(new Label("Управление рекламой"), table,
                sponsorBox, urlField, linkField, addButton);
        return panel;
    }
}
