package ibs124.spring_security_demystified.example.authentication_provider;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import ibs124.spring_security_demystified.core.Constant;

public class RateLimitOauth2AuthenticationProvider implements AuthenticationProvider {

    private final AuthenticationProvider delegate;
    private final Map<String, Instant> cache;

    public RateLimitOauth2AuthenticationProvider(AuthenticationProvider delegate) {
        this.delegate = delegate;
        this.cache = new ConcurrentHashMap<>();
    }

    @Override
    public @Nullable Authentication authenticate(
            Authentication authentication) throws AuthenticationException {

        Authentication parentAuth = delegate.authenticate(authentication);

        if (parentAuth == null) {
            return null;
        }

        if (this.updateCache(parentAuth)) {
            return parentAuth;
        }

        throw new BadCredentialsException(Constant.OAUTH2_RATE_ERROR_MESSAGE);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return delegate.supports(authentication);
    }

    private boolean updateCache(Authentication parentAuth) {
        String name = parentAuth.getName();

        Instant now = Instant.now();

        Instant previousAuthTime = cache.get(name);

        cache.put(name, now);

        return previousAuthTime == null
                || previousAuthTime
                        .plus(Duration.ofMinutes(Constant.OAUTH2_RATE)).isBefore(now);

    }
}
