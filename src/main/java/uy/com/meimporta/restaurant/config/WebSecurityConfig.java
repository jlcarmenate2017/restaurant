package uy.com.meimporta.restaurant.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import uy.com.meimporta.restaurant.interceptors.AuthTokenFilter;

import java.time.LocalDateTime;
import java.util.HashMap;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
public class WebSecurityConfig {
  private final AuthTokenFilter authTokenFilter;
  private final ObjectMapper objectMapper;

  public WebSecurityConfig(AuthTokenFilter authTokenFilter, ObjectMapper objectMapper) {
    this.authTokenFilter = authTokenFilter;
    this.objectMapper = objectMapper;
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) {
    http.csrf(AbstractHttpConfigurer::disable)
        .cors(AbstractHttpConfigurer::disable)
        .sessionManagement(
            httpSecuritySessionManagementConfigurer ->
                httpSecuritySessionManagementConfigurer.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS));
    http.authorizeHttpRequests(
            auth -> {
              auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
              auth.requestMatchers(
                      HttpMethod.POST, "/api/auth/**")
                  .permitAll();
              auth.requestMatchers(
                      HttpMethod.GET,
                      "/actuator/**",
                      "/v3/api-docs/**",
                      "/swagger-ui/**",
                      "/swagger-ui.html",
                      "/change-password/recover-password/**",
                      "/config/**")
                  .permitAll();
              auth.anyRequest().authenticated();
            })
        .exceptionHandling(
            exception ->
                exception.authenticationEntryPoint(
                    (request, response, authException) -> {
                      response.setContentType("application/json;charset=UTF-8");
                      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                      response.getWriter().write(getUnAuthResponse());
                    }));
    http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);
    return http.build();
  }

  private String getUnAuthResponse() throws JsonProcessingException {
    HashMap<String, Object> response = new HashMap<>();
    response.put("title", HttpStatus.UNAUTHORIZED.getReasonPhrase());
    response.put("status", HttpStatus.UNAUTHORIZED.value());
    response.put("timestamp", LocalDateTime.now().toString());
    response.put("detail", "ACCESS DENIED");
    response.put("message", "error.access_denied");
    return objectMapper.writeValueAsString(response);
  }
}
