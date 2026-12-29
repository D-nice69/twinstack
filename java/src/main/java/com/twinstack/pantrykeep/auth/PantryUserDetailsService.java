package com.twinstack.pantrykeep.auth;

import com.twinstack.pantrykeep.domain.User;
import com.twinstack.pantrykeep.domain.UserStore;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class PantryUserDetailsService implements UserDetailsService {
    private final UserStore users;

    public PantryUserDetailsService(UserStore users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = users.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
        return new PantryPrincipal(user);
    }
}
