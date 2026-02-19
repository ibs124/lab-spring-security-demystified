package ibs124.spring_security_demystified.core;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

public abstract class Utils {

    public static String getName(Authentication auth) {
        return Optional
                .of(auth.getPrincipal())
                .filter(OidcUser.class::isInstance)
                .map(OidcUser.class::cast)
                .map(OidcUser::getEmail)
                .orElseGet(auth::getName);
    }

    public static String getType(Object object) {
        return object.getClass().getName();
    }
}
