
package user.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.sql.DataSource;

import user.model.User;
import user.security.PasswordUtil;

/**
 * Provides JDBC-based operations for managing users.
 *
 * <p>This class implements user management operations,
 * including creating, retrieving, updating, and deleting users.</p>
 *
 * @author MohamedYa
 */
public class UserServiceImpl implements UserService {

    private static final String SELECT_ALL_USERS =
            "SELECT ID, FULL_NAME, USERNAME, EMAIL, PASSWORD_HASH FROM USERS";

    private static final String SELECT_USER_BY_ID =
            "SELECT ID, FULL_NAME, USERNAME, EMAIL, PASSWORD_HASH FROM USERS WHERE ID = ?";

    private static final String SELECT_USER_BY_USERNAME =
            "SELECT ID, FULL_NAME, USERNAME, EMAIL, PASSWORD_HASH FROM USERS WHERE USERNAME = ?";

    private static final String SELECT_USER_BY_EMAIL =
            "SELECT ID, FULL_NAME, USERNAME, EMAIL, PASSWORD_HASH FROM USERS WHERE EMAIL = ?";

    private static final String SELECT_USER_BY_USERNAME_OR_EMAIL =
            "SELECT ID, FULL_NAME, USERNAME, EMAIL, PASSWORD_HASH FROM USERS WHERE USERNAME = ? OR EMAIL = ?";

    private static final String INSERT_USER =
            "INSERT INTO USERS (FULL_NAME, USERNAME, EMAIL, PASSWORD_HASH) VALUES (?, ?, ?, ?)";

    private static final String UPDATE_USER =
            "UPDATE USERS SET FULL_NAME = ?, USERNAME = ?, EMAIL = ?, PASSWORD_HASH = ? WHERE ID = ?";

    private static final String UPDATE_USER_PASSWORD =
            "UPDATE USERS SET PASSWORD_HASH = ? WHERE ID = ?";

    private static final String DELETE_USER =
            "DELETE FROM USERS WHERE ID = ?";
 
    private final PasswordUtil passwordUtil = new PasswordUtil();
    /**
     * DataSource used to obtain database connections.
     */
    private final DataSource dataSource;

    /**
     * Creates a UserServiceImpl using the provided DataSource.
     *
     * @param dataSource the DataSource used to connect to the database
     * @throws IllegalArgumentException if dataSource is null
     */
    public UserServiceImpl(DataSource dataSource) {

        if (Objects.isNull(dataSource)) {
            throw new IllegalArgumentException("Missing DataSource");
        }

        this.dataSource = dataSource;
    }

    /**
     * Retrieves all users from the database.
     *
     * @return a list containing all users
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(SELECT_ALL_USERS);
            ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve users", e);
        }

        return users;
    }

    /**
     * Registers a new user in the database.
     *
     * @param user the user information to insert
     * @return true if the user was inserted successfully
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public boolean addUser(User user) {

        if (Objects.isNull(user)) {
            return false;
        }

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(INSERT_USER)
        ) {

            statement.setString(1, user.getName());
            statement.setString(2, user.getUserName());
            statement.setString(3, user.getEmail());
            
           
            String hashedPassword =
                    passwordUtil.hashPassword(user.getPassword());

            statement.setString(4, hashedPassword);
            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert user", e);
        }
    }

    /**
     * Deletes a user using their unique ID.
     *
     * @param id the ID of the user to delete
     * @return true if a user was deleted successfully
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public boolean deleteUser(Long id) {

        if (Objects.isNull(id)) {
            return false;
        }

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(DELETE_USER)
        ) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user", e);
        }
    }

    /**
     * Changes the password of an existing user.
     *
     * @param id the ID of the user
     * @param newPassword the new password hash
     * @return true if the password was updated successfully
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public boolean changePassword(Long id, String newPassword) {

        if (Objects.isNull(id) || Objects.isNull(newPassword)
                || newPassword.isBlank()) {
            return false;
        }

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(UPDATE_USER_PASSWORD)
        ) {

        	 String hashedPassword =
                     passwordUtil.hashPassword(newPassword);

            statement.setString(1, hashedPassword);
            statement.setLong(2, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to change password", e);
        }
    }

    /**
     * Searches for a user using their username.
     *
     * @param userName the username to search for
     * @return the matching user, or null if no user is found
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public User searchUserByUserName(String userName) {

        if (Objects.isNull(userName) || userName.isBlank()) {
            return null;
        }

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(SELECT_USER_BY_USERNAME)
        ) {

            statement.setString(1, userName);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to search user by username", e);
        }

        return null;
    }

    /**
     * Searches for a user using their unique ID.
     *
     * @param id the ID of the user to search for
     * @return the matching user, or null if no user is found
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public User searchUserByUserId(Long id) {

        if (Objects.isNull(id)) {
            return null;
        }

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(SELECT_USER_BY_ID)
        ) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to search user by ID", e);
        }

        return null;
    }

    /**
     * Maps the current ResultSet row to a User object.
     *
     * @param resultSet the ResultSet containing user data
     * @return a User object populated with database values
     * @throws SQLException if a database access error occurs
     */
    private User mapUser(ResultSet resultSet) throws SQLException {

        User user = new User();

        user.setId(resultSet.getLong("ID"));
        user.setName(resultSet.getString("FULL_NAME"));
        user.setUserName(resultSet.getString("USERNAME"));
        user.setEmail(resultSet.getString("EMAIL"));
        user.setPassword(resultSet.getString("PASSWORD_HASH"));

        return user;
    }
}
