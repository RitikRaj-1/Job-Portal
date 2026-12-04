package com.ritik.job.security;

import com.ritik.job.modal.User;
import com.ritik.job.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

@Service
public class CustomUserDetailService implements UserDetailsService {

  private final UserRepository userRepository;

  public CustomUserDetailService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

    User user = userRepository.findByEmail(username);

    if(user == null) {
      throw new UsernameNotFoundException("User not found: " + username);
    }
    GrantedAuthority authority = new SimpleGrantedAuthority(user.getRole().toString());
    Collection<GrantedAuthority> grantedAuthorityCollection = Collections.singletonList(authority);


    return new org.springframework.security.core.userdetails.User(username, user.getPassword(), grantedAuthorityCollection);
  }
}
