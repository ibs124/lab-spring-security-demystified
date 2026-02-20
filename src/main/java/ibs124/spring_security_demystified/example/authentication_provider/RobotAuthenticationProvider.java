package ibs124.spring_security_demystified.example.authentication_provider;

import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import ibs124.spring_security_demystified.core.Constant;
import ibs124.spring_security_demystified.example.filter.RobotAuthentication;

public class RobotAuthenticationProvider implements AuthenticationProvider {

    private final List<String> allowedPasswords;

    public RobotAuthenticationProvider() {
        this.allowedPasswords = Arrays.asList(Constant.ROBOT_PASSWORDS);
    }

    @Override
    public @Nullable Authentication authenticate(
            Authentication authentication) throws AuthenticationException {

        RobotAuthentication authRequest = (RobotAuthentication) authentication;
        String password = authRequest.getPassword();

        boolean passwordIsValid = password != null
                && this.allowedPasswords.contains(password);

        if (passwordIsValid) {
            return RobotAuthentication.authenticated(password);
        } else {
            throw new BadCredentialsException(Constant.ROBOT_DENIED);
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return RobotAuthentication.class
                .isAssignableFrom(authentication);
    }

}
