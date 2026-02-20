package ibs124.spring_security_demystified.example.configurer;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import ibs124.spring_security_demystified.example.authentication_provider.RobotAuthenticationProvider;
import ibs124.spring_security_demystified.example.authentication_provider.RobotFilterV2;

public class RobotLoginConfigurer extends
        AbstractHttpConfigurer<RobotLoginConfigurer, HttpSecurity> {

    @Override
    public void init(HttpSecurity http) {
        // Authentication providers here

        http
                .authenticationProvider(new RobotAuthenticationProvider());
    }

    @Override
    public void configure(HttpSecurity http) {
        // Filters here
        AuthenticationManager authManager = http
        .getSharedObject(AuthenticationManager.class);

        RobotFilterV2 robotFilterV2 = new RobotFilterV2(authManager);
        
        http
        .addFilterBefore(robotFilterV2, UsernamePasswordAuthenticationFilter.class);

    }

}
