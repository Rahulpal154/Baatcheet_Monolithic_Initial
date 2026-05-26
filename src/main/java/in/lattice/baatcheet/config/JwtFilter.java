package in.lattice.baatcheet.config;
import in.lattice.baatcheet.constants.ConstantWords;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.service.UserService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.micrometer.common.lang.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserService userDetailsService;
    private static final Logger filterLogger = LoggerFactory.getLogger(JwtFilter.class);
    @Autowired
    public JwtFilter(JwtUtil jwtUtil, UserService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(jakarta.servlet.http.HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        if (isPublicEndpoint(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String jwtToken = authorizationHeader.substring(7);
            try {
                processToken(jwtToken, request, response, filterChain);
            } catch (ExpiredJwtException e) {
                filterLogger.error("Token has expired: {}", e.getMessage());
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token has expired");
            } catch (JwtException e) {
                filterLogger.error("Invalid token: {}", e.getMessage());
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            }
        } else {
            filterChain.doFilter(request, response);
        }
    }

    private boolean isPublicEndpoint(String requestURI) {
        return "/users/login".equals(requestURI) ||
                "/users/register".equals(requestURI) ||
                "/locations/all".equals(requestURI) ||
                "/tags/all".equals(requestURI) ||
                "/triggers".equals(requestURI) ||
                "/reflections/submissions".equals(requestURI) ||
                requestURI.startsWith("/reflections/submissions/") ||
                requestURI.startsWith(ConstantWords.MEDIA_FILE_PATH) ||
                requestURI.startsWith("/users/mark-as-read/") ||
                requestURI.startsWith("/media") ||
                requestURI.startsWith("/reflections/question/") ||
                requestURI.startsWith("/feedback") ||
                requestURI.startsWith("/story-details/") ||
                requestURI.startsWith("/visitor/") ||
                "/reflections/download/submissionStory".equals(requestURI) ||
                requestURI.matches("/submissions/\\d+/submit");
    }

    private void processToken(String jwtToken, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, jakarta.servlet.FilterChain filterChain) throws IOException, ServletException {
        String username;
        String userEmail;
        Long userMobile;

        try {
            username = jwtUtil.extractUsername(jwtToken);
            userEmail = jwtUtil.extractUserEmail(jwtToken);
            userMobile = jwtUtil.extractMobile(jwtToken);
            filterLogger.debug("Extracted Username: {}" , username);
            filterLogger.debug("Extracted Mobile: {}" , userMobile);
        } catch (ExpiredJwtException e){
            throw e;
        } catch (Exception e) {
            throw new JwtException(e.getMessage());
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserEntity userDetails = getUserDetails(userEmail, userMobile);
            if (userDetails != null && jwtUtil.validateToken(jwtToken, userDetails)) {
                authenticateUser(userDetails);
            } else {
                filterLogger.error("Token validation failed for user: {}" , username); // Debug log
            }
        }

        filterChain.doFilter(request, response);
    }

    private UserEntity getUserDetails(String userEmail, Long userMobile) {
        UserEntity userDetails = null;
        try {
            if (userEmail == null || userEmail.trim().isEmpty()) {
                filterLogger.info("Email is empty. Attempting to load user by phone number.");
                userDetails = userDetailsService.loadUserByUsername(String.valueOf(userMobile));
            } else {
                userDetails = userDetailsService.loadUserByUsername(userEmail);
                if (userDetails == null || userDetails.getUserEmail() == null || userDetails.getUserEmail().isEmpty()) {
                    filterLogger.info("User found with email but email field is empty. Trying phone number.");
                    userDetails = userDetailsService.loadUserByUsername(String.valueOf(userMobile));
                } else {
                    filterLogger.info("User found with email.");
                }
            }
        } catch (UsernameNotFoundException e) {
            filterLogger.error("Error loading user: {}" , e.getMessage());
        }
        return userDetails;
    }

    private void authenticateUser(UserEntity userDetails) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, null);
        SecurityContextHolder.getContext().setAuthentication(authToken);
        filterLogger.debug("Authentication set for user: {}" , userDetails.getUserName()); // Debug log
    }

}