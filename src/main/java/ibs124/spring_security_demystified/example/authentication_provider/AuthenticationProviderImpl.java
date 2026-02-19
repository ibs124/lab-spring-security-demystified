package ibs124.spring_security_demystified.example.authentication_provider;

import static ibs124.spring_security_demystified.example.authentication_provider.Constant.*;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.AuthorityUtils;

import ibs124.spring_security_demystified.core.Constant;

public class AuthenticationProviderImpl implements AuthenticationProvider {

    @Override
    public @Nullable Authentication authenticate(
            Authentication authentication) throws AuthenticationException {

        String usernameRequest = authentication.getName();

        if (usernameRequest.equals(USERNAME)) {
            return this.authenticateByUsername(usernameRequest);
        }
        return null;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class
                .isAssignableFrom(authentication);
    }

    private UsernamePasswordAuthenticationToken authenticateByUsername(String usernmae) {
        return UsernamePasswordAuthenticationToken
                .authenticated(
                        usernmae,
                        null,
                        AuthorityUtils.createAuthorityList(Constant.ROLE_ADMIN));
    }

}
