package in.lattice.baatcheet.config;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;
@Component
public class CookieManager {

    public static final String USER_TYPE_COOKIE_NAME = "user_type";
    public static final String LOGIN_TIMESTAMP_COOKIE_NAME = "login_timestamp";
    public static final String JWT_COOKIE_NAME = "jwt_token";
    public static final String AVATAR_FILE_PATH_COOKIE_NAME = "avatar_file_path";
    private static final int COOKIE_MAX_AGE = 60 * 60 * 24 * 7; // 1 week
    private static final int AUTO_LOGIN_WINDOW_MS = 90 * 60 * 1000; // 1.5 hours
    public static final String VISITOR_ID_COOKIE_NAME = "BaatcheetVisitorId";
    public static final String TRIGGER_ID_COOKIE_NAME = "trigger_id";

    // Set a cookie with user type and timestamp
    public void setUserTypeCookie(HttpServletResponse response, String userType) {
        Cookie userTypeCookie = new Cookie(USER_TYPE_COOKIE_NAME, userType);
        userTypeCookie.setHttpOnly(true);
        userTypeCookie.setPath("/");
        userTypeCookie.setMaxAge(COOKIE_MAX_AGE);
        response.addCookie(userTypeCookie);
    }
    public String generateVisitorId() {
        return UUID.randomUUID().toString();
    }
    public void setVisitorIdCookie(HttpServletResponse response, String visitorId) {
        Cookie visitorIdCookie = new Cookie(VISITOR_ID_COOKIE_NAME, visitorId);
        visitorIdCookie.setHttpOnly(true);
        visitorIdCookie.setPath("/");
        visitorIdCookie.setMaxAge(COOKIE_MAX_AGE);
        response.addCookie(visitorIdCookie);
    }

    // Retrieve the visitor ID from the cookie
    public String getVisitorIdFromCookie(HttpServletRequest request) {
        return getCookieValue(request, VISITOR_ID_COOKIE_NAME);
    }

    // Retrieve the user type from the cookie
    public String getUserTypeFromCookie(HttpServletRequest request) {
        return getCookieValue(request, USER_TYPE_COOKIE_NAME);
    }

    // Set a cookie with the current timestamp
    public void setLoginTimestampCookie(HttpServletResponse response) {
        Cookie loginTimestampCookie = new Cookie(LOGIN_TIMESTAMP_COOKIE_NAME, String.valueOf(System.currentTimeMillis()));
        loginTimestampCookie.setHttpOnly(true);
        loginTimestampCookie.setPath("/");
        loginTimestampCookie.setMaxAge(COOKIE_MAX_AGE);
        response.addCookie(loginTimestampCookie);
    }

    // Retrieve the login timestamp from the cookie
    public Long getLoginTimestampFromCookie(HttpServletRequest request) {
        String timestamp = getCookieValue(request, LOGIN_TIMESTAMP_COOKIE_NAME);
        return timestamp != null ? Long.parseLong(timestamp) : null;
    }

    // Set a JWT token cookie
    public void setJwtCookie(HttpServletResponse response, String jwtToken) {
        Cookie jwtCookie = new Cookie(JWT_COOKIE_NAME, jwtToken);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(COOKIE_MAX_AGE);
        response.addCookie(jwtCookie);
    }

    // Retrieve the JWT token from the cookie
    public String getJwtFromCookie(HttpServletRequest request) {
        return getCookieValue(request, JWT_COOKIE_NAME);
    }

    // Set a cookie with the avatar file path
    public void setAvatarFilePathCookie(HttpServletResponse response, String avatarFilePath) {
        Cookie avatarCookie = new Cookie(AVATAR_FILE_PATH_COOKIE_NAME, avatarFilePath);
        avatarCookie.setHttpOnly(true);
        avatarCookie.setPath("/");
        avatarCookie.setMaxAge(COOKIE_MAX_AGE);
        response.addCookie(avatarCookie);
    }

    // Retrieve the avatar file path from the cookie
    public String getAvatarFilePathFromCookie(HttpServletRequest request) {
        return getCookieValue(request, AVATAR_FILE_PATH_COOKIE_NAME);
    }

    // Remove the user type, login timestamp, and JWT cookies
    public void removeUserCookies(HttpServletResponse response) {
        removeCookie(response, USER_TYPE_COOKIE_NAME);
        removeCookie(response, LOGIN_TIMESTAMP_COOKIE_NAME);
        removeCookie(response, JWT_COOKIE_NAME);
        removeCookie(response, AVATAR_FILE_PATH_COOKIE_NAME);
    }

    // Check if the login timestamp is within the auto-login window
    public boolean isWithinAutoLoginWindow(Long lastLoginTime) {
        if (lastLoginTime == null) {
            return false;
        }
        long currentTime = System.currentTimeMillis();
        return currentTime - lastLoginTime <= AUTO_LOGIN_WINDOW_MS;
    }

    // Utility method to get a cookie value by name
    private String getCookieValue(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    // Utility method to remove a cookie
    private void removeCookie(HttpServletResponse response, String cookieName) {
        Cookie cookie = new Cookie(cookieName, null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0); // Expire immediately
        response.addCookie(cookie);
    }
}