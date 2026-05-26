package in.lattice.baatcheet.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
@Configuration
@EnableWebSecurity
@EnableAsync
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final CookieBasedTrackingFilter cookieBasedTrackingFilter;

    public SecurityConfig(JwtFilter jwtFilter, CookieBasedTrackingFilter cookieBasedTrackingFilter) {
        this.jwtFilter = jwtFilter;
        this.cookieBasedTrackingFilter=cookieBasedTrackingFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorizeRequests ->
                        authorizeRequests
                                .requestMatchers("/actuator/**","/tags/all", "/triggers","/users/login", "/users/register","/media/**", "/swagger-ui/**", "/v3/api-docs/**",
                                        "/locations/all","/homepage/**", "/reflections/submissions/**", "/users/mark-as-read/**", "/users/search","/story-details/**"
                                        , "/reflections/download/submissionStory", "/visitor/**", "/my-story/**", "/media", "/reflections/questions/**","/recaptcha/validate", "/feedback/**").permitAll()
                                .requestMatchers(HttpMethod.GET,"/stories/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/reflections/submissions").permitAll()
                                .anyRequest().authenticated()
                )
                .sessionManagement(sessionManagement ->
                        sessionManagement
                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .csrf(AbstractHttpConfigurer::disable) // Disable CSRF for stateless REST APIs
                .addFilterBefore(cookieBasedTrackingFilter,UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling
                                .authenticationEntryPoint(unauthorizedEntryPoint())
                )
                .logout(logoutConfigurer ->
                        logoutConfigurer
                                .deleteCookies(
                                        CookieManager.USER_TYPE_COOKIE_NAME,
                                        CookieManager.LOGIN_TIMESTAMP_COOKIE_NAME,
                                        CookieManager.JWT_COOKIE_NAME,
                                        CookieManager.VISITOR_ID_COOKIE_NAME,
                                        CookieManager.AVATAR_FILE_PATH_COOKIE_NAME)
                );

        return http.build();
    }
    @Bean
    public AuthenticationEntryPoint unauthorizedEntryPoint() {
        return new AuthenticationEntryPoint() {
            @Override
            public void commence(HttpServletRequest request, HttpServletResponse response, org.springframework.security.core.AuthenticationException authException) throws IOException {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            }
        };
    }

}
