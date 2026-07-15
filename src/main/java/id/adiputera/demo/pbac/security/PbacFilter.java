package id.adiputera.demo.pbac.security;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Filter responsible for populating current user username into UserContextHolder.
 *
 * @author Yusuf F. Adiputera
 */
@Component
public class PbacFilter implements Filter {

    private static final String HEADER_USER_NAME = "X-User-Name";
    private static final String DEFAULT_USER = "cms_user";

    /**
     * Filters incoming HTTP requests and populates UserContextHolder.
     *
     * @param request The servlet request.
     * @param response The servlet response.
     * @param chain The filter chain.
     * @throws IOException If an I/O error occurs.
     * @throws ServletException If a servlet error occurs.
     * @see Filter#doFilter(ServletRequest, ServletResponse, FilterChain)
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest httpServletRequest) {
            String username = httpServletRequest.getHeader(HEADER_USER_NAME);
            if (username == null || username.trim().isEmpty()) {
                username = DEFAULT_USER;
            }
            UserContextHolder.setCurrentUser(username);
        }
        try {
            chain.doFilter(request, response);
        } finally {
            UserContextHolder.clear();
        }
    }
}
