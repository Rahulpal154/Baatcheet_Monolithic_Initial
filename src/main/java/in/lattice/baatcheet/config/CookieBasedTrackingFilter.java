package in.lattice.baatcheet.config;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class CookieBasedTrackingFilter extends OncePerRequestFilter {

    private static final Logger cookieLogger = LoggerFactory.getLogger(CookieBasedTrackingFilter.class);
    private final CookieManager cookieManager;

    public CookieBasedTrackingFilter(CookieManager cookieManager) {
        this.cookieManager = cookieManager;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String userType = cookieManager.getUserTypeFromCookie(request);
        Long loginTimestamp = cookieManager.getLoginTimestampFromCookie(request);
        if (VisitorEnum.USER.toString().equals(userType)) {
            if (loginTimestamp == null || !cookieManager.isWithinAutoLoginWindow(loginTimestamp)) {
                // User is outside the auto-login window or loginTimestamp is missing
                cookieManager.removeUserCookies(response); // Remove user-related cookies (including JWT)
                cookieManager.setUserTypeCookie(response, VisitorEnum.VISITOR.toString()); // Downgrade to Visitor
                cookieManager.setLoginTimestampCookie(response); // Set a new timestamp for the Visitor
                cookieLogger.info("User session expired. Downgraded to visitor.");
            }
        } else if (userType == null || VisitorEnum.VISITOR.toString().equals(userType)) {
            // No user-type cookie found, or the user is already a visitor
            cookieManager.setUserTypeCookie(response, VisitorEnum.VISITOR.toString());
            cookieManager.setLoginTimestampCookie(response);
            cookieLogger.info("Cookies set for visitor.");
        }


        filterChain.doFilter(request, response);
    }

}
