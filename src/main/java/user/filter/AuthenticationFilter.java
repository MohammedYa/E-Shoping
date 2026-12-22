
package user.filter;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

import javax.annotation.Resource;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;

import user.model.User;
import user.security.RememberMeUtil;
import user.service.RememberMeService;
import user.service.UserService;
import user.service.UserServiceImpl;

/**
 * Authentication filter responsible for protecting restricted resources.
 *
 * Allows public resources without authentication and verifies that
 * authenticated users still exist in the database.
 * Restores expired sessions using valid Remember Me tokens.
 */
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    @Resource(name = "jdbc/test")
    private DataSource dataSource;

    private UserService userService;
    private RememberMeService rememberMeService;

    /**
     * Initializes the authentication filter and its services.
     *
     * @param filterConfig the filter configuration
     * @throws ServletException if initialization fails
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {

        userService = new UserServiceImpl(dataSource);

        rememberMeService = new RememberMeService(
                dataSource,
                new RememberMeUtil()
        );
    }

    /**
     * Checks whether the current request is allowed.
     *
     * Public resources are accessible without authentication.
     * Protected resources require a valid session or a valid
     * Remember Me token.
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

        // First, check the existing session.
        if (session != null
                && session.getAttribute("userId") instanceof Long) {

            Long userId = (Long) session.getAttribute("userId");

            User user = userService.searchUserByUserId(userId);

            if (user != null) {
                chain.doFilter(request, response);
                return;
            }

            // Invalidate the session if the user no longer exists.
            session.invalidate();
            session = null;
        }

        // No valid session: try to restore authentication using the cookie.
        String rememberMeToken = getRememberMeToken(httpRequest);

        if (rememberMeToken != null) {

            try {
                Long userId =
                        rememberMeService.getUserIdByToken(rememberMeToken);

                if (userId != null) {

                    User user = userService.searchUserByUserId(userId);

                    if (user != null) {

                        // Create a new session for the authenticated user.
                        HttpSession newSession = httpRequest.getSession(true);

                        newSession.setAttribute("userId", user.getId());
                        newSession.setAttribute(
                                "userName",
                                user.getUserName()
                        );

                        chain.doFilter(request, response);
                        return;
                    }
                }

                // Remove an invalid or expired cookie.
                clearRememberMeCookie(httpRequest, httpResponse);

            } catch (SQLException | NoSuchAlgorithmException e) {
                throw new ServletException(
                        "Failed to validate Remember Me token", e);
            }
        }

        // Redirect unauthenticated users to the login page.
        httpResponse.sendRedirect(
                httpRequest.getContextPath() + "/login"
        );
    }

    /**
     * Retrieves the Remember Me token from the request cookies.
     *
     * @param request the HTTP request
     * @return the token value, or null if the cookie does not exist
     */
    private String getRememberMeToken(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {

            if ("rememberMeToken".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }

    /**
     * Removes the Remember Me cookie from the browser.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     */
    private void clearRememberMeCookie(
            HttpServletRequest request,
            HttpServletResponse response) {

        Cookie cookie = new Cookie("rememberMeToken", "");

        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure());
        cookie.setMaxAge(0);

        String contextPath = request.getContextPath();

        cookie.setPath(
                contextPath.isEmpty() ? "/" : contextPath
        );

        response.addCookie(cookie);
    }
}
