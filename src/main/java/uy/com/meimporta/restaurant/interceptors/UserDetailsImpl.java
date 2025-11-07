package uy.com.meimporta.restaurant.interceptors;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import uy.com.meimporta.restaurant.configdb.entity.Users;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

public class UserDetailsImpl implements UserDetails {
  @Serial private static final long serialVersionUID = 1L;
  private final String userId;
  private final String userName;
  private final String tenantId;
  private final boolean locked;
  @JsonIgnore private final String password;

  private final Collection<? extends GrantedAuthority> authorities;

  public UserDetailsImpl(
      String userId,
      String userName,
      String password,
      String tenantId,
      boolean locked,
      Collection<? extends GrantedAuthority> authorities) {
    this.userId = userId;
    this.userName = userName;
    this.password = password;
    this.authorities = authorities;
    this.tenantId = tenantId;
    this.locked = locked;
  }

  public static UserDetailsImpl build(Users user) {
    List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    return new UserDetailsImpl(
        user.getEmail(),
        user.getName(),
        user.getPassword(),
        user.getTenantId(),
        user.isLocked(),
        authorities);
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return userId;
  }

  public String getTenantId() {
    return tenantId;
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return !locked;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return true;
  }

  public String getName() {
    return this.userName;
  }
}
