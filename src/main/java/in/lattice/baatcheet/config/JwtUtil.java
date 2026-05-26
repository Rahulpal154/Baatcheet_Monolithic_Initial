package in.lattice.baatcheet.config;

import in.lattice.baatcheet.user.entity.UserEntity;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;
    @Value("${jwt.expiration}")
    private long expiration;
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    public String generateToken(UserEntity userDetails) {
        byte[] keyBytes = secretKey.getBytes();
        Key key = Keys.hmacShaKeyFor(keyBytes);
        return Jwts.builder()
                .claim("user_id", userDetails.getUserId())
                .claim("email_id", userDetails.getUserEmail())
                .claim("user_name", userDetails.getUserName())
                .claim("mobile_number", userDetails.getUserMobile())
                .claim("preferred_language", userDetails.getLanguageEnum().ordinal())
                .claim("user_avatar", userDetails.getUserAvatar())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("user_name", String.class);
    }
    public Long extractMobile(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("mobile_number", Long.class);
    }
    public String extractUserEmail(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("email_id", String.class);
    }
    private Claims extractAllClaims(String token) {
        try {
            token = token.replace("Bearer ", "");
            SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            logger.error("Token has expired");
            return Jwts.claims();
        } catch (MalformedJwtException e) {
            logger.error("Malformed token");
            return Jwts.claims();
        } catch (Exception e) {
            logger.error("Error parsing token: {}", e.getMessage());
            return Jwts.claims();
        }
    }
    public String extractUserId(String token) {
        return String.valueOf(extractAllClaims(token).get("user_id"));
    }

    public boolean validateToken(String token, UserEntity userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUserName()) && !isTokenExpired(token));
    }

    public boolean isTokenExpired(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getExpiration()
                    .before(new Date());
        } catch (JwtException e) {
            logger.error("Error Parsing Token: {}", e.getMessage());
            return true;
        }
    }
}