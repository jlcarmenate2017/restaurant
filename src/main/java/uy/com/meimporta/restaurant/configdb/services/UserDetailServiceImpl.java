package uy.com.meimporta.restaurant.configdb.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uy.com.meimporta.restaurant.configdb.entity.Users;
import uy.com.meimporta.restaurant.configdb.repository.UserRepository;
import uy.com.meimporta.restaurant.interceptors.UserDetailsImpl;

@Service
@RequiredArgsConstructor
public class UserDetailServiceImpl implements UserDetailsService {
  public static final String USER_NOT_FOUND_WITH_USERNAME = "User Not Found with user name: ";
  private final UserRepository userRepository;

  @Override
  @Transactional
  public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
    Users user =
        userRepository
            .findByEmail(userId)
            .orElseThrow(
                () -> new UsernameNotFoundException(USER_NOT_FOUND_WITH_USERNAME + userId));
    return UserDetailsImpl.build(user);
  }
}
