
package user.model;

import java.util.Objects;

/**
 * Represents a user in the application.
 *
 * <p>Stores user identification and account information,
 * including the user's name, username, email, and password.</p>
 *
 * @author Mohamed
 */
public class User {

    /** Unique identifier of the user. */
    private Long id;

    /** Full name of the user. */
    private String name;

    /** Unique username of the user. */
    private String userName;

    /** Email address of the user. */
    private String email;

    /**
     * Plain-text password before hashing or stored hash after retrieval.
     */
    private String password;

    /**
     * Creates a user with complete account information and ID.
     *
     * @param id the user ID
     * @param name the full name
     * @param userName the username
     * @param email the email address
     * @param password the password
     */
    public User(Long id, String name, String userName,
                String email, String password) {
        this.id = id;
        this.name = name;
        this.userName = userName;
        this.email = email;
        this.password = password;
    }

    /**
     * Creates a user with complete account information.
     *
     * @param name the full name
     * @param userName the username
     * @param email the email address
     * @param password the password
     */
    public User(String name, String userName,
                String email, String password) {
        this.name = name;
        this.userName = userName;
        this.email = email;
        this.password = password;
    }

    /**
     * Creates an empty User object.
     */
    public User() {
    }

    /**
     * Creates a user with username and password.
     *
     * @param userName the username
     * @param password the password
     */
    public User(String userName, String password) {
        this.userName = userName;
        this.password = password;
    }

    /**
     * Returns the user's ID.
     *
     * @return the user ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the user's ID.
     *
     * @param id the user ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the user's full name.
     *
     * @return the full name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the user's full name.
     *
     * @param name the full name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the username.
     *
     * @return the username
     */
    public String getUserName() {
        return userName;
    }

    /**
     * Sets the username.
     *
     * @param userName the username
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * Returns the email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email address.
     *
     * @param email the email address
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the user's password.
     *
     * @return the password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the user's password.
     *
     * @param password the password
     */
    public void setPassword(String password) {
        this.password = password;
        
        
    }

	@Override
	public int hashCode() {
		return Objects.hash(userName);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		User other = (User) obj;
		return Objects.equals(userName, other.userName);
	}

	@Override
	public String toString() {
		return "User [id=" + id + ", name=" + name + ", userName=" + userName + ", email=" + email + ", password="
				+ password + "]";
	}
}
