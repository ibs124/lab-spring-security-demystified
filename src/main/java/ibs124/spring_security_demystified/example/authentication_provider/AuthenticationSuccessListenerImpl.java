package ibs124.spring_security_demystified.example.authentication_provider;

import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;

import ibs124.spring_security_demystified.core.Utils;

public class AuthenticationSuccessListenerImpl
        implements ApplicationListener<AuthenticationSuccessEvent> {

    @Override
    public void onApplicationEvent(AuthenticationSuccessEvent event) {
        Authentication auth = event.getAuthentication();

        String authType = Utils.getType(auth);

        String authName = Utils.getName(auth);

        String log = String.format("""

                authentication = success
                type = %s
                name = %s

                    """, authType, authName);

        System.out.println(log);
    }

}
