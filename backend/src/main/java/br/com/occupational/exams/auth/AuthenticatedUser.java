package br.com.occupational.exams.auth;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public record AuthenticatedUser(
        Long id,
        String fullName,
        String accessRegistration,
        UserRole role,
        boolean mustChangePassword
) implements UserDetails {

    public static AuthenticatedUser from(UserEntity user) {
        return new AuthenticatedUser(user.getId(), user.getFullName(), user.getAccessRegistration(),
                user.getRole(), user.isMustChangePassword());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String authority = mustChangePassword ? "ROLE_PASSWORD_CHANGE_REQUIRED" : "ROLE_" + role.name();
        return List.of(new SimpleGrantedAuthority(authority));
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return accessRegistration;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}