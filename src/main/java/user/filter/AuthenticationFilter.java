
package user.filter;

import java.io.IOException;

import javax.annotation.Resource;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;

import user.model.User;
import user.service.UserService;
import user.service.UserServiceImpl;

/**
 * Authentication filter responsible for protecting restricted resources.
 *
 * Allows public resources without authentication and verifies that
 * authenticated users still exist in the database.
 */
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    @Resource(name = "jdbc/test")
    private DataSource dataSource;

    private UserService userService;

    /**
     * Initializes the authentication filter and its UserService.
     *
     * @param filterConfig the filter configuration
     * @throws ServletException if initialization fails
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        userService = new UserServiceImpl(dataSource);
    }

    /**
     * Checks whether the current request is allowed.
     *
     * Public resources are accessible without authentication.
     * Protected resources require a valid session and an existing user
     * record in the database.
     *
     * @param request the incoming request
     * @param response the outgoing response
     * @param chain the filter chain
     * @throws IOException if an input or output error occurs
     * @throws ServletException if a servlet-related error occurs
     */
    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);

        String path = httpRequest.getServletPath();

        // Identify publicly accessible resources.
        boolean isPublicPath =
                path.equals("/login")
                || path.equals("/register")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/");

        if (isPublicPath) {
            chain.doFilter(request, response);
            return;
        }

        // Verify that the session contains a valid user ID.
        if (session != null
                && session.getAttribute("userId") instanceof Long) {

            Long userId = (Long) session.getAttribute("userId");

            User user = userService.searchUserByUserId(userId);

            // Allow access only if the user still exists in the database.
            if (user != null) {
                chain.doFilter(request, response);
                return;
            }

            // Invalidate the session if the user no longer exists.
            session.invalidate();
        }

        // Redirect unauthenticated users to the login page.
        httpResponse.sendRedirect(
                httpRequest.getContextPath() + "/login"
        );
    }
}
