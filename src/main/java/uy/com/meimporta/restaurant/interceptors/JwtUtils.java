package uy.com.meimporta.restaurant.interceptors;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Component;
import uy.com.meimporta.restaurant.config.RestaurantConfig;
import uy.com.meimporta.restaurant.config.TenantContext;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponse;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponseBase;
import uy.com.meimporta.restaurant.configdb.dto.Token;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Component
public class JwtUtils {

  public static final String AUTHORITIES = "authorities";
  public static final String INVALID_JWT_SIGNATURE = "Invalid JWT signature: {}";
  public static final String INVALID_JWT_TOKEN = "Invalid JWT token: {}";
  public static final String JWT_TOKEN_IS_UNSUPPORTED = "JWT token is unsupported: {}";
  public static final String JWT_CLAIMS_STRING_IS_EMPTY = "JWT claims string is empty: {}";
  public static final String ROLE_TOKEN = "ROLE_TOKEN";
  public static final String ROLE_REFRESH_TOKEN = "ROLE_REFRESH_TOKEN";
  public static final String ROLE_SUPERVISOR = "ROLE_SUPERVISOR";
  public static final String ROLE_SUPPORT_SUPERVISOR = "ROLE_SUPPORT_SUPERVISOR";
  public static final String USER_INFORMATION = "userInformation";
  private final RestaurantConfig configuration;
  private final SecretKey key;

  public JwtUtils(RestaurantConfig configuration) {
    this.configuration = configuration;
    this.key = getSigningKey(configuration.getPlatform().getSecret());
  }

  public LoginResponse generateJwtToken(TenantContext context) {
    return getJwt(context.getUserId(), context, context.getRole());
  }

  public static TenantContext getAuth(AuthExpress express) {
    TenantContext context =
            TenantContext.builder()
                    .tenantId(express.getTenantId())
                    .userId(express.getUserId())
                    .userName(express.getUserName())
                    .supervisorId(express.getSupervisorId())
                    .supervisorName(express.getSupervisorName())
                    .role(express.getRole())
                    .build();
    if (express.getTerminal() != null) {
      context.setTerminalId(express.getTerminal().getId());
      context.setTerminalName(express.getTerminal().getName());
      context.setChainId(express.getTerminal().getStore().getChain().getId());
      context.setChainName(express.getTerminal().getStore().getChain().getFantasyName());
      context.setStoreId(express.getTerminal().getStore().getId());
      context.setStoreName(express.getTerminal().getStore().getName());
    }
    return context;
  }

  public LoginResponse getJwt(String userId, TenantContext auth, TokenRole role) {
    Date date = new Date();
    Date expiration = new Date(date.getTime() + configuration.getPlatform().getExpiration());
    Date refreshExpiration =
            new Date(date.getTime() + configuration.getPlatform().getRefreshExpiration());
    return LoginResponse.builder()
            .accessToken(
                    Token.builder()
                            .token(
                                    Jwts.builder()
                                            .subject(userId)
                                            .issuedAt(date)
                                            .claim(
                                                    AUTHORITIES,
                                                    AuthorityUtils.commaSeparatedStringToAuthorityList(
                                                                    ROLE_TOKEN + "," + role)
                                                            .stream()
                                                            .map(GrantedAuthority::getAuthority)
                                                            .toList())
                                            .claim(USER_INFORMATION, auth)
                                            .expiration(expiration)
                                            .signWith(key)
                                            .compact())
                            .issuedAt(date)
                            .expiresAt(expiration)
                            .build())
            .refreshToken(
                    Token.builder()
                            .token(
                                    Jwts.builder()
                                            .subject(userId)
                                            .issuedAt(date)
                                            .claim(
                                                    AUTHORITIES,
                                                    AuthorityUtils.commaSeparatedStringToAuthorityList(
                                                                    ROLE_REFRESH_TOKEN + "," + role)
                                                            .stream()
                                                            .map(GrantedAuthority::getAuthority)
                                                            .toList())
                                            .claim(USER_INFORMATION, auth)
                                            .expiration(refreshExpiration)
                                            .signWith(key)
                                            .compact())
                            .issuedAt(date)
                            .expiresAt(refreshExpiration)
                            .build())
            .build();
  }


  public LoginResponseBase getJwtOrder(Long id, TenantContext auth) {
    Date date = new Date();
    Date expiration = new Date(date.getTime() + configuration.getPlatform().getExpirationOrder());
    return LoginResponseBase.builder()
            .accessToken(
                    Token.builder()
                            .token(
                                    Jwts.builder()
                                            .subject(id.toString())
                                            .issuedAt(date)
                                            .claim(
                                                    AUTHORITIES,
                                                    AuthorityUtils.commaSeparatedStringToAuthorityList(
                                                                    ROLE_TOKEN + "," + TokenRole.ROLE_ORDER)
                                                            .stream()
                                                            .map(GrantedAuthority::getAuthority)
                                                            .toList())
                                            .claim(USER_INFORMATION, auth)
                                            .expiration(expiration)
                                            .signWith(key)
                                            .compact())
                            .issuedAt(date)
                            .expiresAt(expiration)
                            .build())
            .build();
  }

  private SecretKey getSigningKey(String secret) {
    byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public Claims getClaimByToken(String jwtToken) {
    try {
      return Jwts.parser().verifyWith(key).build().parseSignedClaims(jwtToken).getPayload();
    } catch (Exception ex) {
      log.info("Error validate token: " + ex.getMessage());
      return null;
    }
  }

  public boolean validateJwtToken(String authToken) {
    try {
      Jwts.parser().verifyWith(key).build().parseSignedClaims(authToken);
      return true;
    } catch (SignatureException e) {
      log.error(INVALID_JWT_SIGNATURE, e.getMessage());
    } catch (MalformedJwtException e) {
      log.error(INVALID_JWT_TOKEN, e.getMessage());
    } catch (ExpiredJwtException ignored) {

    } catch (UnsupportedJwtException e) {
      log.error(JWT_TOKEN_IS_UNSUPPORTED, e.getMessage());
    } catch (IllegalArgumentException e) {
      log.error(JWT_CLAIMS_STRING_IS_EMPTY, e.getMessage());
    }
    return false;
  }
}
