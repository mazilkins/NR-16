package NewsRos.view;

import NewsRos.model.NewsPost;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.function.Consumer;

public class HomeView {

    private final List<NewsPost> newsPosts;
    private final Runnable openNewsList;
    private final Consumer<NewsPost> openPost;

    public HomeView(List<NewsPost> newsPosts, Runnable openNewsList, Consumer<NewsPost> openPost) {
        this.newsPosts = newsPosts;
        this.openNewsList = openNewsList;
        this.openPost = openPost;
    }

    public VBox getView() {
        VBox home = new VBox(15);
        home.setPadding(new Insets(20));

        Label welcome = new Label("Добро пожаловать на NewsRos.ru");
        welcome.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        Label description = new Label("Ваш источник достоверных новостей. Свежие события, аналитика и эксклюзивы.");
        description.setWrapText(true);

        VBox latest = new VBox(5);
        latest.getChildren().add(new Label("Последние новости:"));

        if (newsPosts.isEmpty()) {
            latest.getChildren().add(new Label("Новостей пока нет."));
        }

        newsPosts.stream()
                .sorted((a, b) -> b.getPublished().compareTo(a.getPublished()))
                .limit(3)
                .forEach(post -> {
                    String text = "• " + post.getTitle() + " (" + post.getAuthor() + ")"
                            + (post.isPremium() ? " 🔒" : "");
                    Hyperlink link = new Hyperlink(text);
                    link.setOnAction(e -> openPost.accept(post));
                    latest.getChildren().add(link);
                });

        Button openNewsButton = new Button("Перейти к новостям");
        openNewsButton.setOnAction(event -> openNewsList.run());

        home.getChildren().addAll(welcome, description, latest, openNewsButton);
        return home;
    }
}
