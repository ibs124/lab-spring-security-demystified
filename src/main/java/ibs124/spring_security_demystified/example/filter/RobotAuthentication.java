package ibs124.spring_security_demystified.example.filter;

import static ibs124.spring_security_demystified.example.filter.RobotConstant.*;

import java.util.Collection;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;

public class RobotAuthentication implements Authentication {

    private final boolean isAuthenticated;
    private final Collection<? extends GrantedAuthority> authorities;
    private final String password;

    public RobotAuthentication(
            boolean isAuthenticated,
            Collection<? extends GrantedAuthority> authorities,
            String password) {
        this.isAuthenticated = isAuthenticated;
        this.authorities = authorities;
        this.password = password;
    }

    public static RobotAuthentication unauthenticated(String password) {
        return new RobotAuthentication(
                false,
                Collections.emptyList(),
                password);
    }

    public static RobotAuthentication authenticated(String password) {
        return new RobotAuthentication(
                true,
                AuthorityUtils.createAuthorityList(RobotConstant.ROLE_ROBOT),
                null);
    }

    @Override
    public String getName() {
        return USERNAME_ROBOT;
    }

    @Override
    public @Nullable Object getPrincipal() {
        return this.getName();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public boolean isAuthenticated() {
        return this.isAuthenticated;
    }

    @Override
    public @Nullable Object getCredentials() {
        return null;
    }

    @Override
    public @Nullable Object getDetails() {
        return null;
    }

    @Override
    public void setAuthenticated(boolean isAuthenticated)
            throws IllegalArgumentException {
    }

    public String getPassword() {
        return password;
    }

}
