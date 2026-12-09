package NewsRos.view;

import NewsRos.model.Comment;
import NewsRos.model.NewsPost;
import NewsRos.model.User;
import NewsRos.service.CommentService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/** Проверка доступа к премиум-новостям выполняется ДО открытия экрана (см. HelloApplication). */
public class NewsDetailView {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final NewsPost post;
    private final User currentUser;
    private final CommentService commentService;
    private final Runnable backAction;
    private final Consumer<String> showAlert;

    private final VBox commentsList = new VBox(8);

    public NewsDetailView(NewsPost post, User currentUser, CommentService commentService,
                          Runnable backAction, Consumer<String> showAlert) {
        this.post = post;
        this.currentUser = currentUser;
        this.commentService = commentService;
        this.backAction = backAction;
        this.showAlert = showAlert;
    }

    public VBox getView() {
        VBox detail = new VBox(10);
        detail.setPadding(new Insets(15));

        Label title = new Label(post.getTitle());
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setWrapText(true);

        Label authorDate = new Label("Автор: " + post.getAuthor() + " | " + post.getPublished().format(FMT));

        TextArea content = new TextArea(post.getContent());
        content.setEditable(false);
        content.setWrapText(true);
        content.setPrefRowCount(10);

        Button backButton = new Button("← Назад к списку");
        backButton.setOnAction(e -> backAction.run());

        detail.getChildren().addAll(backButton, title, authorDate, content, createCommentsSection());
        return detail;
    }

    private VBox createCommentsSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10, 0, 0, 0));

        Label header = new Label("Комментарии:");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        TextArea commentField = new TextArea();
        commentField.setPromptText("Введите комментарий...");
        commentField.setPrefRowCount(3);
        commentField.setWrapText(true);

        Button addButton = new Button("Добавить комментарий");
        addButton.setOnAction(e -> {
            String text = commentField.getText().trim();
            if (text.isEmpty()) {
                showAlert.accept("Комментарий не может быть пустым.");
                return;
            }
            String author = currentUser != null ? currentUser.getEmail() : "Гость";
            Comment added = commentService.addComment(post.getId(), author, text);

            if (added == null) {
                showAlert.accept("Не удалось добавить комментарий.");
                return;
            }
            commentField.clear();
            reloadComments();   // остаёмся на странице новости
        });

        reloadComments();
        box.getChildren().addAll(header, commentField, addButton, commentsList);
        return box;
    }

    private void reloadComments() {
        commentsList.getChildren().clear();
        List<Comment> comments = commentService.getComments(post.getId());

        if (comments.isEmpty()) {
            commentsList.getChildren().add(new Label("Комментариев пока нет."));
            return;
        }

        for (Comment c : comments) {
            Label meta = new Label(c.getAuthor() + " · " + c.getCreatedAt().format(FMT));
            meta.setFont(Font.font("Arial", FontWeight.BOLD, 11));

            Label text = new Label(c.getText());
            text.setWrapText(true);

            VBox body = new VBox(2, meta, text);
            HBox row = new HBox(10, body);
            row.setAlignment(Pos.TOP_LEFT);

            if (currentUser != null && currentUser.isAdmin()) {
                Button delete = new Button("✕");
                delete.setOnAction(e -> {
                    commentService.deleteComment(c.getId());
                    reloadComments();
                });
                row.getChildren().add(delete);
            }
            commentsList.getChildren().add(row);
        }
    }
}
