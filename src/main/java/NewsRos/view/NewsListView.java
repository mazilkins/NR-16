package NewsRos.view;

import NewsRos.model.NewsPost;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

public class NewsListView {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final ObservableList<NewsPost> newsPosts;
    private final Consumer<NewsPost> openNews;
    private final Consumer<String> showAlert;

    public NewsListView(ObservableList<NewsPost> newsPosts, Consumer<NewsPost> openNews, Consumer<String> showAlert) {
        this.newsPosts = newsPosts;
        this.openNews = openNews;
        this.showAlert = showAlert;
    }

    public VBox getView() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        // Фильтр работает поверх общего списка и не портит его (раньше поиск затирал список целиком).
        FilteredList<NewsPost> filtered = new FilteredList<>(newsPosts, p -> true);

        TextField searchField = new TextField();
        searchField.setPromptText("Поиск по заголовку или автору");
        searchField.textProperty().addListener((obs, old, text) -> {
            String q = text == null ? "" : text.trim().toLowerCase();
            filtered.setPredicate(p -> q.isEmpty()
                    || p.getTitle().toLowerCase().contains(q)
                    || p.getAuthor().toLowerCase().contains(q));
        });

        TableView<NewsPost> table = new TableView<>(filtered);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Новости не найдены"));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<NewsPost, String> titleColumn = new TableColumn<>("Заголовок");
        titleColumn.setCellValueFactory(d -> d.getValue().titleProperty());

        TableColumn<NewsPost, String> authorColumn = new TableColumn<>("Автор");
        authorColumn.setCellValueFactory(d -> d.getValue().authorProperty());

        TableColumn<NewsPost, String> dateColumn = new TableColumn<>("Дата");
        dateColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPublished().format(FMT)));

        TableColumn<NewsPost, String> accessColumn = new TableColumn<>("Доступ");
        accessColumn.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().isPremium() ? "🔒 Подписчикам" : "Свободный"));

        table.getColumns().addAll(titleColumn, authorColumn, dateColumn, accessColumn);

        table.setRowFactory(tv -> {
            TableRow<NewsPost> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    openNews.accept(row.getItem());
                }
            });
            return row;
        });

        Button openButton = new Button("Открыть выбранное");
        openButton.setOnAction(e -> {
            NewsPost selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert.accept("Выберите новость.");
            } else {
                openNews.accept(selected);
            }
        });

        box.getChildren().addAll(new Label("Список новостей (двойной клик — открыть)"),
                searchField, table, openButton);
        return box;
    }
}
