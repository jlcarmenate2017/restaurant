package uy.com.meimporta.restaurant.configdb.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import uy.com.meimporta.restaurant.config.TenantContext;
import uy.com.meimporta.restaurant.configdb.dto.Login;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponse;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponseBase;
import uy.com.meimporta.restaurant.configdb.entity.QRTableGenerated;
import uy.com.meimporta.restaurant.configdb.repository.QRTableGeneratedRepository;
import uy.com.meimporta.restaurant.configdb.services.listeners.TerminalListener;
import uy.com.meimporta.restaurant.exception.CustomCredencialsExpiredException;
import uy.com.meimporta.restaurant.exception.UnauthorizedException;
import uy.com.meimporta.restaurant.exception.UserAlreadyLoggedInException;
import uy.com.meimporta.restaurant.interceptors.AuthExpress;
import uy.com.meimporta.restaurant.interceptors.JwtUtils;
import uy.com.meimporta.restaurant.interceptors.TenantContextHolder;
import uy.com.meimporta.restaurant.interceptors.TokenRole;
import uy.com.meimporta.restaurant.interceptors.UserDetailsImpl;
import uy.com.meimporta.restaurant.tenant.entities.admin.Terminal;
import uy.com.meimporta.restaurant.tenant.service.TerminalService;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
  private final QRTableGeneratedRepository repository;
  private final AuthenticationManager authenticationManager;
  private final RedisUtilService redisUtilService;
  private final TerminalService terminalService;
  private final JwtUtils jwtUtils;
  private final List<TerminalListener> terminalListeners;
  private final ObjectMapper objectMapper;
  public static final String USER_INFORMATION = "userInformation";

  public LoginResponse login(Login loginRequest) {
    UserDetailsImpl userPrincipal = authenticate(loginRequest);
    return getLoginResponse(loginRequest, userPrincipal);
  }

  private LoginResponse getLoginResponse(Login loginRequest, UserDetailsImpl userPrincipal) {
    checkUserLoggedIn(userPrincipal.getUsername(), loginRequest.isForce());
    AuthExpress express =
            AuthExpress.builder()
                    .tenantId(userPrincipal.getTenantId())
                    .userId(userPrincipal.getUsername())
                    .userName(userPrincipal.getName())
                    .role(TokenRole.ROLE_LOGIN)
                    .build();
    TenantContext context = JwtUtils.getAuth(express);
    LoginResponse response =
            jwtUtils.getJwt(express.getUserId(), context, express.getRole());
    redisUtilService.setUser(userPrincipal.getUsername(), response);
    return response;
  }


  public void checkUserLoggedIn(String userId, boolean force) {
    boolean exists = redisUtilService.existUser(userId);
    if (exists && !force) {
      throw new UserAlreadyLoggedInException();
    } else if (exists) {
      try {
        LoginResponse response = redisUtilService.getUser(userId);
        if (response != null) {
          Claims claims = jwtUtils.getClaimByToken(response.getRefreshToken().getToken());
          TenantContext context =
                  objectMapper.convertValue(claims.get(USER_INFORMATION), TenantContext.class);
          if (context != null && context.getTerminalId() != null && context.getUserId() != null) {
            String user =
                    redisUtilService.getTerminal(context.getTenantId(), context.getTerminalId());
            if (user != null && user.equals(context.getUserId())) {
              redisUtilService.deleteTerminal(context.getTenantId(), context.getTerminalId());
            }
          }
        }
      } catch (Exception e) {
        log.error("Error getting user from redis", e);
      }
      redisUtilService.deleteUser(userId);
    }
  }


  private UserDetailsImpl authenticate(Login loginRequest) {
    try {
      Authentication authentication =
              authenticationManager.authenticate(
                      new UsernamePasswordAuthenticationToken(
                              loginRequest.getUser(), loginRequest.getPassword()));

      SecurityContextHolder.getContext().setAuthentication(authentication);
      return (UserDetailsImpl) authentication.getPrincipal();

    } catch (CredentialsExpiredException cee) {
      throw new CustomCredencialsExpiredException();
    }
  }

  public LoginResponseBase loginByMagicLink(@Valid String uuid) {
    Optional<QRTableGenerated> data = repository.findById(uuid);
    if (data.isPresent()) {
      return jwtUtils.getJwtOrder(data.get().getTableId(), TenantContext.builder()
              .tenantId(data.get().getTenantId())
              .tableId(data.get().getTableId())
              .build());
    }
    throw new UnauthorizedException();
  }

  public @Nullable LoginResponse selectTerminal(Long posId) {
    Terminal terminal = terminalService.getTerminal(posId);
    for (TerminalListener listener : terminalListeners) {
      listener.validate(TenantContextHolder.getContext().getUserId(), terminal);
    }
    TenantContext context =
            JwtUtils.getAuth(
                    AuthExpress.builder()
                            .terminal(terminal)
                            .tenantId(TenantContextHolder.getContext().getTenantId())
                            .userName(TenantContextHolder.getContext().getUserName())
                            .userId(TenantContextHolder.getContext().getUserId())
                            .role(TokenRole.ROLE_APP)
                            .build());
    LoginResponse response = generateNewToken(context);
    redisUtilService.cleanTerminalUsedByEmployee(context.getTenantId(), context.getUserId());
    redisUtilService.setTerminal(
            TenantContextHolder.getContext().getTenantId(),
            terminal.getId(),
            context.getUserId());
    return response;
  }

  public LoginResponse generateNewToken(TenantContext express) {
    LoginResponse response = jwtUtils.generateJwtToken(express);
    redisUtilService.setUser(express.getUserId(), response);
    if (express.getTerminalId() != null) {
      redisUtilService.setTerminal(
              express.getTenantId(), express.getTerminalId(), express.getUserId());
    }
    return response;
  }
}
