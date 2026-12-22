
package user.controller;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

import javax.servlet.http.Cookie;

import user.security.RememberMeUtil;
import user.service.RememberMeService;
import java.io.IOException;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;

import user.model.User;
import user.security.PasswordUtil;
import user.service.UserService;
import user.service.UserServiceImpl;

/**
 * Handles user registration, authentication, account deletion,
 * and logout requests.
 */
@WebServlet(urlPatterns = {
        "/register",
        "/login",
        "/deleteAccount",
        "/logout",
        "/forgotPassword"
})
public class UserController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Resource(name = "jdbc/test")
    private DataSource dataSource;
    private RememberMeService rememberMeService;
    private UserService userService;

    /**
     * Initializes the UserService with the injected DataSource.
     */
    @Override
    public void init() throws ServletException {
        userService = new UserServiceImpl(dataSource);

        rememberMeService = new RememberMeService(
                dataSource,
                new RememberMeUtil()
        );
    }
    /**
     * Handles GET requests for login, registration, and logout.
     */
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/login".equals(path)) {

            request.getRequestDispatcher("/auth/login.jsp")
                   .forward(request, response);

        } else if ("/register".equals(path)) {

            request.getRequestDispatcher("/auth/register.jsp")
                   .forward(request, response);

        } else if ("/logout".equals(path)) {

            logout(request,response);

            response.sendRedirect(
                    request.getContextPath() + "/login");

        }else if ("/forgotPassword".equals(path)) {

            request.getRequestDispatcher("auth/forgetPassword.jsp")
                   .forward(request, response);

        }else {

            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * Handles POST requests for registration, login, and account deletion.
     */
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/register".equals(path)) {

            registerUser(request, response);

        } else if ("/login".equals(path)) {

            loginUser(request, response);

        } else if ("/deleteAccount".equals(path)) {

            HttpSession session = request.getSession(false);

            if (session == null
                    || !(session.getAttribute("userId") instanceof Long)) {

                response.sendRedirect(
                        request.getContextPath() + "/login");
                return;
            }

            long id = (Long) session.getAttribute("userId");

            deleteAccount(request, response, id);

        } else if ("/forgotPassword".equals(path)) {

        	changePassword (request, response);

        }else {

            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * Registers a new user after validating the submitted information.
     */
    private void registerUser(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String userName = request.getParameter("userName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (isEmpty(name) || isEmpty(userName)
                || isEmpty(email) || isEmpty(password)) {

            sendError(request, response,
                    "registerError",
                    "All fields are required",
                    "register");
            return;
        }

        List<User> users = userService.getAllUsers();

        boolean emailExists = users.stream()
                .anyMatch(user ->
                        email.equalsIgnoreCase(user.getEmail()));

        if (emailExists) {
            sendError(request, response,
                    "userEmailError",
                    "Email already exists",
                    "register");
            return;
        }

        boolean userNameExists = users.stream()
                .anyMatch(user ->
                        userName.equalsIgnoreCase(user.getUserName()));

        if (userNameExists) {
            sendError(request, response,
                    "userNameError",
                    "Username already exists",
                    "register");
            return;
        }

        User user = new User(null, name, userName, email, password);

        boolean registered = userService.addUser(user);

        if (registered) {

            response.sendRedirect(
                    request.getContextPath() + "/login");

        } else {

            sendError(request, response,
                    "registerError",
                    "Registration failed. Please try again.",
                    "register");
        }
    }

    /**
     * Authenticates a user using their username and password.
     * @throws SQLException 
     * @throws NoSuchAlgorithmException 
     */
    /**
     * Authenticates a user using their username and password.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws ServletException if authentication processing fails
     * @throws IOException if a response operation fails
     */
    private void loginUser(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String userName = request.getParameter("userName");
        String password = request.getParameter("password");

        boolean isRememberMe =
                "true".equals(request.getParameter("rememberMe"));

        if (isEmpty(userName) || isEmpty(password)) {

            sendError(request, response,
                    "loginError",
                    "Username and password are required",
                    "login");
            return;
        }

        User existingUser =
                userService.searchUserByUserName(userName);

        if (existingUser == null) {

            sendError(request, response,
                    "userNameError",
                    "Username is incorrect",
                    "login");
            return;
        }

        PasswordUtil passwordUtil = new PasswordUtil();

        boolean correctPassword = passwordUtil.verifyPassword(
                password,
                existingUser.getPassword());

        if (!correctPassword) {

            sendError(request, response,
                    "passwordError",
                    "Password is incorrect",
                    "login");
            return;
        }

        // Create persistent login token only if Remember Me is selected.
        if (isRememberMe) {
            try {
                String token = rememberMeService.createRememberMeToken(
                        existingUser.getId());

                Cookie rememberMeCookie =
                        new Cookie("rememberMeToken", token);

                rememberMeCookie.setHttpOnly(true);
                rememberMeCookie.setSecure(request.isSecure());
                rememberMeCookie.setMaxAge(3 * 24 * 60 * 60);

                String contextPath = request.getContextPath();

                rememberMeCookie.setPath(
                        contextPath.isEmpty() ? "/" : contextPath);

                response.addCookie(rememberMeCookie);

            } catch (SQLException | NoSuchAlgorithmException e) {
                throw new ServletException(
                        "Failed to create Remember Me token", e);
            }
        }
        // Create authenticated session.
        HttpSession session = request.getSession();

        session.setAttribute("userId", existingUser.getId());
        session.setAttribute("userName", existingUser.getUserName());

        response.sendRedirect(
                request.getContextPath() + "/showItems");
    }
    /**
     * Deletes the currently authenticated user's account.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param id the authenticated user's ID
     */
    private void deleteAccount(
            HttpServletRequest request,
            HttpServletResponse response,
            long id)
            throws ServletException, IOException {

        boolean isDeleted = userService.deleteUser(id);

        if (isDeleted) {

            logout(request,response);

            response.sendRedirect(
                    request.getContextPath() + "/login");

        } else {

            request.setAttribute(
                    "deleteAccountError",
                    "Account deletion failed. Please try again.");

            request.getRequestDispatcher("/showItems")
                   .forward(request, response);
        }
    }


/**
 * Logs out the current user by deleting the Remember Me token,
 * clearing its browser cookie, and invalidating the session.
 *
 * @param request the HTTP request
 * @param response the HTTP response
 * @throws ServletException if token deletion fails
 * @throws IOException if a response operation fails
 */
private void logout(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

    // Delete the persistent login token from the database.
    Cookie[] cookies = request.getCookies();

    if (cookies != null) {
        for (Cookie cookie : cookies) {

            if ("rememberMeToken".equals(cookie.getName())) {
                try {
                    rememberMeService.deleteRememberMeToken(
                            cookie.getValue());

                } catch (SQLException | NoSuchAlgorithmException e) {
                    throw new ServletException(
                            "Failed to delete Remember Me token", e);
                }

                // Remove the cookie from the browser.
                Cookie expiredCookie =
                        new Cookie("rememberMeToken", "");

                expiredCookie.setHttpOnly(true);
                expiredCookie.setSecure(request.isSecure());
                expiredCookie.setMaxAge(0);

                String contextPath = request.getContextPath();

                expiredCookie.setPath(
                        contextPath.isEmpty() ? "/" : contextPath);

                response.addCookie(expiredCookie);
                break;
            }
        }
    }

    // Invalidate the current session.
    HttpSession session = request.getSession(false);

    if (session != null) {
        session.invalidate();
    }

    
}

    /**
     * Changes the password of an existing user after validating
     * the user's username and email address.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws IOException if a redirection or response operation fails
     */
    /**
     * Changes the password of an existing user after validating
     * the username and email address.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @throws ServletException if forwarding the request fails
     * @throws IOException if a redirection or forwarding operation fails
     */
    private void changePassword(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String userName = request.getParameter("userName");
        String email = request.getParameter("email");
        String newPassword = request.getParameter("newPassword");

        // Validate required fields
        if (userName == null || userName.isBlank()
                || email == null || email.isBlank()
                || newPassword == null || newPassword.isBlank()) {

            sendError(request, response,
                    "errorMessage",
                    "All fields are required.",
                    "forgetPassword");
            return;
        }

        // Check whether the user exists
        User user = checkUserExist(userName);

        if (user == null) {
            sendError(request, response,
                    "errorMessage",
                    "User not found.",
                    "forgetPassword");
            return;
        }

        // Verify email address
        if (user.getEmail() == null
                || !user.getEmail().equals(email)) {

            sendError(request, response,
                    "errorMessage",
                    "Email does not match the username.",
                    "forgetPassword");
            return;
        }

        // Update password
        boolean isUpdated = userService.changePassword(
                user.getId(), newPassword);

        if (isUpdated) {
            request.getSession().setAttribute(
                    "successMessage",
                    "Password updated successfully. Please login.");

            response.sendRedirect(request.getContextPath() + "/login");

        } else {
            sendError(request, response,
                    "errorMessage",
                    "Failed to update password.",
                    "forgetPassword");
        }
    }
    /**
     * Checks whether a string is null, empty, or contains only whitespace.
     *
     * @param value the string to validate
     * @return true if the string is empty or null
     */
    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Sets an error message as a request attribute and forwards
     * the request to the specified authentication JSP.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param attributeName the request attribute name
     * @param message the error message
     * @param redirectPath the JSP page name inside the auth directory
     */
    private void sendError(
            HttpServletRequest request,
            HttpServletResponse response,
            String attributeName,
            String message,
            String redirectPath)
            throws ServletException, IOException {

        request.setAttribute(attributeName, message);

        request.getRequestDispatcher(
                "/auth/" + redirectPath + ".jsp")
                .forward(request, response);
    }
    private User checkUserExist(String userName) {
    	
		return this.userService.searchUserByUserName(userName);
	}
}
