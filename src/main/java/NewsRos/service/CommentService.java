package NewsRos.service;

import NewsRos.DatabaseConnection;
import NewsRos.model.Comment;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CommentService {

    public List<Comment> getComments(int newsId) {
        List<Comment> comments = new ArrayList<>();
        String sql = "SELECT id, news_id, author, text, created_at FROM comments WHERE news_id = ? ORDER BY id DESC";

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, newsId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDateTime created;
                    try {
                        created = LocalDateTime.parse(rs.getString("created_at"));
                    } catch (Exception e) {
                        created = LocalDateTime.now();
                    }
                    comments.add(new Comment(rs.getInt("id"), rs.getInt("news_id"),
                            rs.getString("author"), rs.getString("text"), created));
                }
            }
        } catch (SQLException e) {
            throw new ServiceException("Не удалось загрузить комментарии: " + e.getMessage(), e);
        }
        return comments;
    }

    public Comment addComment(int newsId, String author, String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String safeAuthor = (author == null || author.isBlank()) ? "Гость" : author;
        LocalDateTime now = LocalDateTime.now().withNano(0);

        String sql = "INSERT INTO comments(news_id, author, text, created_at) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, newsId);
            ps.setString(2, safeAuthor);
            ps.setString(3, text);
            ps.setString(4, now.toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Comment(keys.getInt(1), newsId, safeAuthor, text, now);
            }
        } catch (SQLException e) {
            throw new ServiceException("Не удалось добавить комментарий: " + e.getMessage(), e);
        }
    }

    public void deleteComment(int id) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("DELETE FROM comments WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ServiceException("Не удалось удалить комментарий: " + e.getMessage(), e);
        }
    }
}
