package NewsRos.model;

import java.time.LocalDateTime;

public class Comment {

    private final int id;
    private final int newsId;
    private final String author;
    private final String text;
    private final LocalDateTime createdAt;

    public Comment(int id, int newsId, String author, String text, LocalDateTime createdAt) {
        this.id = id;
        this.newsId = newsId;
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getNewsId() { return newsId; }
    public String getAuthor() { return author; }
    public String getText() { return text; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
