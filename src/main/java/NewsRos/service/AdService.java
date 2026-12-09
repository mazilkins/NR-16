package NewsRos.service;

import NewsRos.DatabaseConnection;
import NewsRos.model.Advertisement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdService {

    public List<Advertisement> getAll() {
        List<Advertisement> ads = new ArrayList<>();

        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT id, image_url, link, sponsor_name FROM advertisements ORDER BY id")) {
            while (rs.next()) {
                ads.add(new Advertisement(rs.getInt("id"), rs.getString("image_url"),
                        rs.getString("link"), rs.getString("sponsor_name")));
            }
        } catch (SQLException e) {
            throw new ServiceException("Не удалось загрузить рекламу: " + e.getMessage(), e);
        }
        return ads;
    }

    public Advertisement add(String imageUrl, String link, String sponsorName) {
        String sql = "INSERT INTO advertisements(image_url, link, sponsor_name) VALUES (?, ?, ?)";

        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, imageUrl == null ? "" : imageUrl);
            ps.setString(2, link);
            ps.setString(3, sponsorName == null ? "" : sponsorName);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Advertisement(keys.getInt(1), imageUrl == null ? "" : imageUrl, link,
                        sponsorName == null ? "" : sponsorName);
            }
        } catch (SQLException e) {
            throw new ServiceException("Не удалось добавить рекламу: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("DELETE FROM advertisements WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ServiceException("Не удалось удалить рекламу: " + e.getMessage(), e);
        }
    }
}
