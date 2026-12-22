
package user.service;

import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import javax.sql.DataSource;

import user.security.RememberMeUtil;

/**
 * Handles persistent login token management.
 */
public class RememberMeService {

    private final DataSource dataSource;
    private final RememberMeUtil rememberMeUtil;

    /**
     * Constructs the RememberMeService.
     *
     * @param dataSource the database connection source
     * @param rememberMeUtil the token utility
     */
    public RememberMeService(
            DataSource dataSource,
            RememberMeUtil rememberMeUtil) {

        if (Objects.isNull(dataSource)) {
            throw new IllegalArgumentException("Missing DataSource");
        }

        if (Objects.isNull(rememberMeUtil)) {
            throw new IllegalArgumentException("Missing RememberMeUtil");
        }

        this.dataSource = dataSource;
        this.rememberMeUtil = rememberMeUtil;
    }

    /**
     * Creates and stores a persistent login token for a user.
     *
     * @param userId the ID of the user
     * @return the original token to be stored in the browser cookie
     * @throws SQLException if a database error occurs
     * @throws NoSuchAlgorithmException if SHA-256 is unavailable
     */
    public String createRememberMeToken(Long userId)
            throws SQLException, NoSuchAlgorithmException {

        if (Objects.isNull(userId) || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        String token = rememberMeUtil.generateToken();
        String tokenHash = rememberMeUtil.hashToken(token);

        // Set token expiration to 3 days.
        Timestamp expiryDate = Timestamp.from(
                Instant.now().plus(3, ChronoUnit.DAYS)
        );

        String sql = "INSERT INTO REMEMBER_ME_TOKENS "
                + "(USER_ID, TOKEN_HASH, EXPIRY_DATE) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, userId);
            statement.setString(2, tokenHash);
            statement.setTimestamp(3, expiryDate);

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted != 1) {
                throw new SQLException("Failed to create Remember Me token");
            }
        }

        return token;
    }

    /**
     * Validates a persistent login token and retrieves its user ID.
     *
     * @param token the original token received from the browser cookie
     * @return the associated user ID, or null if the token is invalid or expired
     * @throws SQLException if a database error occurs
     * @throws NoSuchAlgorithmException if SHA-256 is unavailable
     */
    public Long getUserIdByToken(String token)
            throws SQLException, NoSuchAlgorithmException {

        if (token == null || token.isBlank()) {
            return null;
        }

        String tokenHash = rememberMeUtil.hashToken(token);

        String sql = "SELECT USER_ID "
                + "FROM REMEMBER_ME_TOKENS "
                + "WHERE TOKEN_HASH = ? "
                + "AND EXPIRY_DATE > SYSTIMESTAMP";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, tokenHash);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getLong("USER_ID");
                }
            }
        }

        return null;
    }

/**
 * Deletes a persistent login token from the database.
 *
 * @param token the original token received from the browser cookie
 * @throws SQLException if a database error occurs
 * @throws NoSuchAlgorithmException if SHA-256 is unavailable
 */
public void deleteRememberMeToken(String token)
        throws SQLException, NoSuchAlgorithmException {

    if (token == null || token.isBlank()) {
        return;
    }

    String tokenHash = rememberMeUtil.hashToken(token);

    String sql = "DELETE FROM REMEMBER_ME_TOKENS "
            + "WHERE TOKEN_HASH = ?";

    try (Connection connection = dataSource.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, tokenHash);
        statement.executeUpdate();
    }
}

}
