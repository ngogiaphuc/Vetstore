package com.vetstore.security;

import com.vetstore.entity.Permission;
import com.vetstore.entity.User;
import com.vetstore.entity.UserRole;
import com.vetstore.enums.UserStatus;
import com.vetstore.repository.PermissionRepository;
import com.vetstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepository
                .findWithRolesByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "KhÃ´ng tÃ¬m tháº¥y user: " + username
                        )
                );

        Set<GrantedAuthority> authorities =
                new LinkedHashSet<>();

        // ROLE
        user.getUserRoles()
                .stream()
                .map(UserRole::getRole)
                .forEach(role ->
                        authorities.add(
                                new SimpleGrantedAuthority(
                                        "ROLE_" + role.getName()
                                )
                        )
                );

        // PERMISSION
        for (Permission permission :
                permissionRepository
                        .findPermissionsByUsername(username)) {

            authorities.add(
                    new SimpleGrantedAuthority(
                            permission.getCode()
                    )
            );
        }

        return new CustomUserDetails(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getStatus() == UserStatus.ACTIVE,
                authorities
        );
    }
}
