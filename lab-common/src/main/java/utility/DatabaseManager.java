package utility;

import main_classes.Color;
import main_classes.Coordinates;
import main_classes.Dragon;
import main_classes.DragonCharacter;
import main_classes.Person;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Слой работы с PostgreSQL: хранит пользователей и объекты коллекции.
 */
public class DatabaseManager implements AutoCloseable {
    private final Connection connection;

    public DatabaseManager(DatabaseConfig config) throws SQLException {
        this.connection = DriverManager.getConnection(config.getUrl(), config.getUser(), config.getPassword());
    }

    /**
     * Создаёт необходимые таблицы и sequence, если их ещё нет.
     */
    public synchronized void initializeSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE SEQUENCE IF NOT EXISTS dragon_id_seq START WITH 1 INCREMENT BY 1");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS app_users ("
                            + "id SERIAL PRIMARY KEY,"
                            + "login VARCHAR(80) UNIQUE NOT NULL,"
                            + "password_hash CHAR(128) NOT NULL"
                            + ")"
            );
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS dragons ("
                            + "id BIGINT PRIMARY KEY DEFAULT nextval('dragon_id_seq'),"
                            + "owner_id INTEGER NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,"
                            + "name TEXT NOT NULL,"
                            + "coordinates_x DOUBLE PRECISION NOT NULL CHECK (coordinates_x <= 155),"
                            + "coordinates_y INTEGER NOT NULL,"
                            + "creation_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),"
                            + "age INTEGER NOT NULL CHECK (age > 0),"
                            + "description TEXT,"
                            + "weight BIGINT NOT NULL CHECK (weight > 0),"
                            + "character VARCHAR(20) NOT NULL,"
                            + "killer_name TEXT,"
                            + "killer_height INTEGER,"
                            + "killer_eye_color VARCHAR(20),"
                            + "CHECK ((killer_name IS NULL AND killer_height IS NULL AND killer_eye_color IS NULL) "
                            + "OR (killer_name IS NOT NULL AND killer_height IS NOT NULL AND killer_height > 0))"
                            + ")"
            );
        }
    }

    /**
     * Загружает все объекты из базы в память сервера.
     */
    public synchronized List<Dragon> loadCollection() throws SQLException {
        List<Dragon> result = new ArrayList<Dragon>();
        String sql = "SELECT d.*, u.login AS owner_login "
                + "FROM dragons d JOIN app_users u ON d.owner_id = u.id ORDER BY d.id";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(readDragon(rs));
            }
        }
        return result;
    }

    /**
     * Регистрирует пользователя, сохраняя SHA-512 хэш пароля.
     */
    public synchronized boolean register(String login, String password) throws SQLException {
        if (!isValidCredential(login) || password == null || password.isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO app_users(login, password_hash) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login.trim());
            statement.setString(2, hashPassword(password));
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                return false;
            }
            throw e;
        }
    }

    /**
     * Проверяет логин и пароль пользователя.
     */
    public synchronized boolean authenticate(String login, String password) throws SQLException {
        if (!isValidCredential(login) || password == null) {
            return false;
        }
        String sql = "SELECT password_hash FROM app_users WHERE login = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login.trim());
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getString("password_hash").equals(hashPassword(password));
            }
        }
    }

    /**
     * Добавляет Dragon в БД. id и creation_date генерируются средствами БД.
     */
    public synchronized Dragon insertDragon(Dragon dragon, String ownerLogin) throws SQLException {
        Integer ownerId = findUserId(ownerLogin);
        if (ownerId == null) {
            throw new SQLException("Пользователь не найден.");
        }
        String sql = "INSERT INTO dragons(owner_id, name, coordinates_x, coordinates_y, age, description, weight, character, "
                + "killer_name, killer_height, killer_eye_color) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id, creation_date";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            fillDragonFields(statement, dragon, ownerId, false, 1);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("База данных не вернула id нового объекта.");
                }
                dragon.setId(rs.getLong("id"));
                dragon.setCreationDate(toZonedDateTime(rs.getTimestamp("creation_date")));
                dragon.setOwnerLogin(ownerLogin);
                return dragon;
            }
        }
    }

    /**
     * Обновляет объект, только если он принадлежит указанному пользователю.
     */
    public synchronized boolean updateDragon(Long id, Dragon dragon, String ownerLogin) throws SQLException {
        Integer ownerId = findUserId(ownerLogin);
        if (ownerId == null) {
            return false;
        }
        String sql = "UPDATE dragons SET name = ?, coordinates_x = ?, coordinates_y = ?, age = ?, description = ?, "
                + "weight = ?, character = ?, killer_name = ?, killer_height = ?, killer_eye_color = ? "
                + "WHERE id = ? AND owner_id = ? RETURNING creation_date";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            fillDragonFields(statement, dragon, ownerId, true, 1);
            statement.setLong(11, id);
            statement.setInt(12, ownerId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                dragon.setId(id);
                dragon.setCreationDate(toZonedDateTime(rs.getTimestamp("creation_date")));
                dragon.setOwnerLogin(ownerLogin);
                return true;
            }
        }
    }

    /**
     * Удаляет объект, только если он принадлежит указанному пользователю.
     */
    public synchronized boolean deleteDragonById(Long id, String ownerLogin) throws SQLException {
        Integer ownerId = findUserId(ownerLogin);
        if (ownerId == null) {
            return false;
        }
        String sql = "DELETE FROM dragons WHERE id = ? AND owner_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.setInt(2, ownerId);
            return statement.executeUpdate() > 0;
        }
    }

    /**
     * Удаляет все объекты указанного пользователя.
     */
    public synchronized int deleteOwnedDragons(String ownerLogin) throws SQLException {
        Integer ownerId = findUserId(ownerLogin);
        if (ownerId == null) {
            return 0;
        }
        String sql = "DELETE FROM dragons WHERE owner_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ownerId);
            return statement.executeUpdate();
        }
    }

    @Override
    public synchronized void close() throws SQLException {
        connection.close();
    }

    private void fillDragonFields(PreparedStatement statement,
                                  Dragon dragon,
                                  int ownerId,
                                  boolean updateMode,
                                  int startIndex) throws SQLException {
        int index = startIndex;
        if (!updateMode) {
            statement.setInt(index++, ownerId);
        }
        statement.setString(index++, dragon.getName());
        statement.setDouble(index++, dragon.getCoordinates().getX());
        statement.setInt(index++, dragon.getCoordinates().getY());
        statement.setInt(index++, dragon.getAge());
        statement.setString(index++, dragon.getDescription());
        statement.setLong(index++, dragon.getWeight());
        statement.setString(index++, dragon.getCharacter().name());

        Person killer = dragon.getKiller();
        if (killer == null) {
            statement.setNull(index++, Types.VARCHAR);
            statement.setNull(index++, Types.INTEGER);
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index++, killer.getName());
            statement.setInt(index++, killer.getHeight());
            statement.setString(index, killer.getEyeColor() == null ? null : killer.getEyeColor().name());
        }
    }

    private Integer findUserId(String login) throws SQLException {
        if (!isValidCredential(login)) {
            return null;
        }
        String sql = "SELECT id FROM app_users WHERE login = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login.trim());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getInt("id");
            }
        }
    }

    private Dragon readDragon(ResultSet rs) throws SQLException {
        Coordinates coordinates = Coordinates.builder()
                .x(rs.getDouble("coordinates_x"))
                .y(rs.getInt("coordinates_y"))
                .build();

        Person killer = null;
        String killerName = rs.getString("killer_name");
        if (killerName != null) {
            String eyeColor = rs.getString("killer_eye_color");
            killer = Person.builder()
                    .name(killerName)
                    .height(rs.getInt("killer_height"))
                    .eyeColor(eyeColor == null ? null : Color.valueOf(eyeColor))
                    .build();
        }

        return Dragon.builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .coordinates(coordinates)
                .creationDate(toZonedDateTime(rs.getTimestamp("creation_date")))
                .age(rs.getInt("age"))
                .description(rs.getString("description"))
                .weight(rs.getLong("weight"))
                .character(DragonCharacter.valueOf(rs.getString("character")))
                .killer(killer)
                .ownerLogin(rs.getString("owner_login"))
                .build();
    }

    private ZonedDateTime toZonedDateTime(Timestamp timestamp) {
        return ZonedDateTime.ofInstant(timestamp.toInstant(), ZoneId.systemDefault());
    }

    private boolean isValidCredential(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-512 недоступен в текущей JVM.", e);
        }
    }
}
