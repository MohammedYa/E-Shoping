
package user.service;

import java.util.List;

import user.model.User;

/**
 * Defines the operations available for managing users.
 *
 * @author MohamedYa
 */
public interface UserService {

    /**
     * Retrieves all users.
     *
     * @return a list containing all users
     */
    List<User> getAllUsers();

    /**
     * Registers a new user.
     *
     * @param user the user to register
     * @return true if the user was added successfully
     */
    boolean addUser(User user);

    /**
     * Deletes a user using their ID.
     *
     * @param id the ID of the user to delete
     * @return true if the user was deleted successfully
     */
    boolean deleteUser(Long id);

    /**
     * Changes the password of an existing user.
     *
     * @param id the ID of the user
     * @param newPassword the new password hash
     * @return true if the password was updated successfully
     */
    boolean changePassword(Long id, String newPassword);

    /**
     * Searches for a user by username.
     *
     * @param userName the username to search for
     * @return the matching user, or null if not found
     */
    User searchUserByUserName(String userName);

    /**
     * Searches for a user by ID.
     *
     * @param id the user ID
     * @return the matching user, or null if not found
     */
    User searchUserByUserId(Long id);
}
