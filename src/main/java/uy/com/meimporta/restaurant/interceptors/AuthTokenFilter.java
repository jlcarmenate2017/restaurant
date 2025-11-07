package uy.com.meimporta.restaurant.interceptors;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import uy.com.meimporta.restaurant.config.TenantContext;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponse;
import uy.com.meimporta.restaurant.configdb.services.RedisUtilService;
import uy.com.meimporta.restaurant.exception.UnauthorizedException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Component
public class AuthTokenFilter extends OncePerRequestFilter {
  public static final String USER_INFORMATION = "userInformation";
  public static final String AUTHORITIES = "authorities";
  public static final String AUTHORIZATION = "Authorization";
  public static final String BEARER = "Bearer ";
  public static final String AUTHENTICATE = "/authenticate";
  private final JwtUtils jwtUtils;
  private final ObjectMapper objectMapper;
  private final RedisUtilService redisUtilService;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws IOException, ServletException {
    try {
      String jwt = parseJwt(request);
      if (jwt != null
          && !request.getRequestURI().contains(AUTHENTICATE)
          && jwtUtils.validateJwtToken(jwt)) {
        Claims claims = jwtUtils.getClaimByToken(jwt);
        if (claims != null && claims.get(AUTHORITIES) != null) {
          setAuthentication(jwt, claims);
        } else {
          SecurityContextHolder.clearContext();
        }
      }
      filterChain.doFilter(request, response);
    } catch (ExpiredJwtException
        | UnsupportedJwtException
        | MalformedJwtException e) {
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
    }
  }

  private void setAuthentication(String jwt, Claims claims) {
    List<String> authorities = new ArrayList<>((List<String>) claims.get(AUTHORITIES));
    TenantContext context =
        objectMapper.convertValue(claims.get(USER_INFORMATION), TenantContext.class);
    if (!authorities.contains(TokenRole.ROLE_ORDER.toString())) {
      validateTokenIsValid(jwt, authorities, context);
    }
    TenantContextHolder.setContext(context);
    String subject = getSubject(authorities);
    UsernamePasswordAuthenticationToken auth =
        new UsernamePasswordAuthenticationToken(
            subject, null, authorities.stream().map(SimpleGrantedAuthority::new).toList());
    SecurityContextHolder.getContext().setAuthentication(auth);
  }

  private static String getSubject(List<String> authorities) {

    if (authorities.contains(TokenRole.ROLE_ORDER)) {
      return TenantContextHolder.getContext().getSupervisorId();
    }
    if (authorities.contains(JwtUtils.ROLE_SUPERVISOR)) {
      return TenantContextHolder.getContext().getSupervisorId();
    }
    return TenantContextHolder.getContext().getUserId();
  }

  private void validateTokenIsValid(String jwt, List<String> authorities, TenantContext context) {
    if (authorities.contains(JwtUtils.ROLE_SUPERVISOR)) {
      LoginResponse response = redisUtilService.getSupervisorUser(context.getSupervisorId());
      if (response == null) {
        throw new UnauthorizedException();
      }
      redisUtilService.deleteSupervisorUser(context.getSupervisorId());
    } else if (authorities.contains(JwtUtils.ROLE_SUPPORT_SUPERVISOR)) {
      LoginResponse response = redisUtilService.getSupportSupervisorUser(context.getUserId());
      if (response == null) {
        throw new UnauthorizedException();
      }
      redisUtilService.deleteSupportSupervisorUser(context.getUserId());
    } else {
      LoginResponse loginResponse = redisUtilService.getUser(context.getUserId());
      if ((loginResponse == null)
          || ((authorities.contains(JwtUtils.ROLE_TOKEN)
                  && !loginResponse.getAccessToken().getToken().equals(jwt))
              || authorities.contains(JwtUtils.ROLE_REFRESH_TOKEN)
                  && !loginResponse.getRefreshToken().getToken().equals(jwt))) {
        throw new UnauthorizedException();
      }
    }
  }

  private String parseJwt(HttpServletRequest request) {
    String headerAuth = request.getHeader(AUTHORIZATION);
    if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(BEARER)) {
      return headerAuth.substring(7);
    }
    return null;
  }
}
