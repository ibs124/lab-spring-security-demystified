package ibs124.spring_security_demystified.filter;

import static ibs124.spring_security_demystified.filter.RobotConstant.*;

import java.util.Collection;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;

public class RobotAuthentication implements Authentication {

    @Override
    public String getName() {
        return ROBOT_NAME;
    }

    @Override
    public @Nullable Object getPrincipal() {
        return this.getName();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return AuthorityUtils.createAuthorityList(ROBOT_ROLE);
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
    public boolean isAuthenticated() {
        return true;
    }

    @Override
    public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
        // Since isAuthenticated() is always true (otherwise this == null)
        // this method body is empty
    }

}
