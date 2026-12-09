package NewsRos.service;

import NewsRos.DatabaseConnection;
import NewsRos.model.NewsPost;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NewsService {

    public List<NewsPost> getAllNews() {
        List<NewsPost> news = new ArrayList<>();
        String sql = "SELECT id, title, content, author, published, premium FROM news ORDER BY id DESC";

        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                news.add(map(rs));
            }
        } catch (SQLException e) {
            throw new ServiceException("Не удалось загрузить новости: " + e.getMessage(), e);
        }
        return news;
    }

    public NewsPost addNews(String title, String content, String author, boolean premium) {
        String sql = "INSERT INTO news(title, content, author, published, premium) VALUES (?, ?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now().withNano(0);
        String safeContent = content == null ? "" : content;

        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, safeContent);
            ps.setString(3, author);
            ps.setString(4, now.toString());
            ps.setInt(5, premium ? 1 : 0);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new NewsPost(keys.getInt(1), title, safeContent, author, now, premium);
            }
        } catch (SQLException e) {
            throw new ServiceException("Не удалось добавить новость: " + e.getMessage(), e);
        }
    }

    /** Комментарии удаляются каскадно (ON DELETE CASCADE). */
    public void deleteNews(int id) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("DELETE FROM news WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ServiceException("Не удалось удалить новость: " + e.getMessage(), e);
        }
    }

    private NewsPost map(ResultSet rs) throws SQLException {
        LocalDateTime published;
        try {
            published = LocalDateTime.parse(rs.getString("published"));
        } catch (Exception e) {
            published = LocalDateTime.now();
        }
        return new NewsPost(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("content"),
                rs.getString("author"),
                published,
                rs.getInt("premium") == 1
        );
    }
}
