package NewsRos.service;

import NewsRos.DatabaseConnection;
import NewsRos.model.User;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.*;
import java.util.Base64;
import java.util.regex.Pattern;

/** Пользователи хранятся в БД, пароли — в виде PBKDF2-хеша с солью. */
public class UserService {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final int ITERATIONS = 65_536;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    public static final String DEFAULT_ADMIN_EMAIL = "admin@newsros.ru";
    public static final String DEFAULT_ADMIN_PASSWORD = "admin12345";

    /** Создаёт администратора по умолчанию, если в системе нет ни одного. */
    public void ensureDefaultAdmin() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users WHERE admin = 1")) {
            if (rs.next() && rs.getInt(1) == 0) {
                insert(DEFAULT_ADMIN_EMAIL, DEFAULT_ADMIN_PASSWORD, true);
            }
        } catch (SQLException e) {
            throw new ServiceException("Ошибка БД: " + e.getMessage(), e);
        }
    }

    /** @throws IllegalArgumentException с текстом, пригодным для показа пользователю */
    public User register(String email, String password) {
        String normalized = normalize(email);

        if (!EMAIL.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Введите корректный email.");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Пароль должен содержать не менее 8 символов.");
        }
        if (exists(normalized)) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует.");
        }
        return insert(normalized, password, false);
    }

    /** @return пользователь или null, если email/пароль неверны */
    public User login(String email, String password) {
        String sql = "SELECT id, email, password_hash, salt, subscribed, admin FROM users WHERE email = ?";

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, normalize(email));

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                byte[] salt = Base64.getDecoder().decode(rs.getString("salt"));
                byte[] expected = Base64.getDecoder().decode(rs.getString("password_hash"));
                byte[] actual = hash(password == null ? "" : password, salt);

                if (!MessageDigest.isEqual(expected, actual)) {
                    return null;
                }
                return new User(rs.getInt("id"), rs.getString("email"),
                        rs.getInt("subscribed") == 1, rs.getInt("admin") == 1);
            }
        } catch (SQLException e) {
            throw new ServiceException("Ошибка БД: " + e.getMessage(), e);
        }
    }

    public void setSubscribed(User user, boolean subscribed) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("UPDATE users SET subscribed = ? WHERE id = ?")) {
            ps.setInt(1, subscribed ? 1 : 0);
            ps.setInt(2, user.getId());
            ps.executeUpdate();
            user.setSubscribed(subscribed);
        } catch (SQLException e) {
            throw new ServiceException("Ошибка БД: " + e.getMessage(), e);
        }
    }

    // ---------- внутреннее ----------

    private User insert(String email, String password, boolean admin) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = hash(password, salt);

        String sql = "INSERT INTO users(email, password_hash, salt, subscribed, admin) VALUES (?, ?, ?, 0, ?)";

        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, email);
            ps.setString(2, Base64.getEncoder().encodeToString(hash));
            ps.setString(3, Base64.getEncoder().encodeToString(salt));
            ps.setInt(4, admin ? 1 : 0);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new User(keys.getInt(1), email, false, admin);
            }
        } catch (SQLException e) {
            throw new ServiceException("Ошибка БД: " + e.getMessage(), e);
        }
    }

    private boolean exists(String email) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("SELECT 1 FROM users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new ServiceException("Ошибка БД: " + e.getMessage(), e);
        }
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private static byte[] hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
