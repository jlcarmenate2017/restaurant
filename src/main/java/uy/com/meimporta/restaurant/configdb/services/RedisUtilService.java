package uy.com.meimporta.restaurant.configdb.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import uy.com.meimporta.restaurant.config.RestaurantConfig;
import uy.com.meimporta.restaurant.configdb.dto.LoginResponse;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisUtilService {
  private final StringRedisTemplate redisTemplate;
  private final ObjectMapper objectMapper;
  public static final String USERS_AUTH = "users-auth:";
  public static final String SUPERVISOR_AUTH = "supervisor-auth:";
  private static final String TERMINAL_USED_PREFIX = "terminal-used:";
  private static final String SESSION_DEVICE_PREFIX = "device:";
  private static final String SUPPORT_SUPERVISOR_AUTH = "support-supervisor-auth:";
  private final RestaurantConfig configuration;

  public boolean isTerminalPresent(String tenantId, String terminalId) {
    return redisTemplate.opsForValue().get(TERMINAL_USED_PREFIX + tenantId + ":" + terminalId)
        != null;
  }

  public String getTerminal(String tenantId, Long terminalId) {
    return redisTemplate.opsForValue().get(TERMINAL_USED_PREFIX + tenantId + ":" + terminalId);
  }

  public LoginResponse getUser(String userId) {
    String login = redisTemplate.opsForValue().get(USERS_AUTH + userId);
    if (login != null) {
      try {
        return objectMapper.readValue(login, LoginResponse.class);
      } catch (Exception e) {
        log.error(e.getMessage(), e);
      }
    }
    return null;
  }

  public LoginResponse getSupervisorUser(String userId) {
    String login = redisTemplate.opsForValue().get(SUPERVISOR_AUTH + userId);
    if (login != null) {
      try {
        return objectMapper.readValue(login, LoginResponse.class);
      } catch (JsonProcessingException e) {
        log.error(e.getMessage(), e);
        return null;
      }
    }
    return null;
  }

  public boolean existUser(String userId) {
    return Boolean.TRUE.equals(redisTemplate.hasKey(USERS_AUTH + userId));
  }

  public void setUser(String userId, LoginResponse response) {
    setUserWithPrefix(USERS_AUTH, userId, response);
  }

  public void setSuperVisorUser(String userId, LoginResponse response) {
    setUserWithPrefix(SUPERVISOR_AUTH, userId, response);
  }

  public void setSupportSuperVisorUser(String userId, LoginResponse response) {
    setUserWithPrefix(SUPPORT_SUPERVISOR_AUTH, userId, response);
  }

  public LoginResponse getSupportSupervisorUser(String userId) {
    String login = redisTemplate.opsForValue().get(SUPPORT_SUPERVISOR_AUTH + userId);
    try {
      return objectMapper.readValue(login, LoginResponse.class);
    } catch (JsonProcessingException e) {
      log.error(e.getMessage(), e);
      return null;
    }
  }

  public void deleteSupportSupervisorUser(String userId) {
    redisTemplate.delete(SUPPORT_SUPERVISOR_AUTH + userId);
  }

  public void setUserWithPrefix(String prefix, String userId, LoginResponse response) {
    try {
      redisTemplate
          .opsForValue()
          .set(
              prefix + userId,
              objectMapper.writeValueAsString(response),
              configuration.getPlatform().getRefreshExpiration(),
              TimeUnit.MILLISECONDS);
    } catch (JsonProcessingException e) {
      log.error(e.getMessage(), e);
    }
  }

  public void setTerminal(String companyId, Long terminalId, String userId) {
    redisTemplate
        .opsForValue()
        .set(
            TERMINAL_USED_PREFIX + companyId + ":" + terminalId,
            userId,
            configuration.getPlatform().getRefreshExpiration(),
            TimeUnit.MILLISECONDS);
  }


  public void cleanTerminalUsedByEmployee(String tenantId, String userId) {
    Set<String> terminals = keysTerminal(tenantId);
    terminals.parallelStream()
            .forEach(
                    key -> {
                      String userValue = getTerminalByKey(key);
                      if (userValue.equals(userId)) {
                        delete(key);
                      }
                    });
  }

  public Set<String> keysTerminal(String companyId) {
    return redisTemplate.keys(TERMINAL_USED_PREFIX + companyId);
  }

  public String getTerminalByKey(String key) {
    return redisTemplate.opsForValue().get(key);
  }

  public void deleteTerminal(String companyId, Long terminalId) {
    redisTemplate.delete(TERMINAL_USED_PREFIX + companyId + ":" + terminalId);
  }

  public void deleteUser(String userId) {
    redisTemplate.delete(USERS_AUTH + userId);
  }

  public void deleteSupervisorUser(String userId) {
    redisTemplate.delete(SUPERVISOR_AUTH + userId);
  }

  public void delete(String key) {
    redisTemplate.delete(key);
  }

  public void deleteClientDeviceId(String clientDeviceId) {
    redisTemplate.delete(SESSION_DEVICE_PREFIX + clientDeviceId);
  }
}
