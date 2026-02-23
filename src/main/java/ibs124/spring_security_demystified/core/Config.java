package ibs124.spring_security_demystified.core;

import static ibs124.spring_security_demystified.core.Constant.*;
import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import ibs124.spring_security_demystified.example.authentication_provider.MyAuthenticationProvider;
import ibs124.spring_security_demystified.example.authentication_provider.RateLimitOauth2AuthenticationProvider;
import ibs124.spring_security_demystified.example.authentication_provider.RobotAuthenticationProvider;
import ibs124.spring_security_demystified.example.authentication_provider.RobotFilterV2;
import ibs124.spring_security_demystified.example.configurer.RobotConfigurer;
import ibs124.spring_security_demystified.example.event.MyAuthenticationSuccessListener;

@Configuration
@EnableWebSecurity
public class Config {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity httpSecurity,
            RobotFilterV2 robotFilterV2) {

        return httpSecurity
                .authenticationProvider(new MyAuthenticationProvider())

                .authorizeHttpRequests(x -> x
                        .requestMatchers(URL_PUBLIC).permitAll()
                        .anyRequest().authenticated())

                .formLogin(withDefaults())

                .oauth2Login(configurer -> configurer.withObjectPostProcessor(
                        new ObjectPostProcessor<AuthenticationProvider>() {
                            @Override
                            public <O extends AuthenticationProvider> O postProcess(
                                    O object) {
                                return (O) new RateLimitOauth2AuthenticationProvider(object);
                            }
                        }))

                // Instead of .addFilterBefore(robotFilterV2,
                // UsernamePasswordAuthenticationFilter.class)
                .with(new RobotConfigurer())

                .build();
    }

    @Bean
    RobotFilterV2 robotFilterV2(AuthenticationEventPublisher publisher) {
        RobotAuthenticationProvider authProvider = new RobotAuthenticationProvider();
        ProviderManager providerManager = new ProviderManager(authProvider);
        providerManager.setAuthenticationEventPublisher(publisher);
        RobotFilterV2 robotFilterV2 = new RobotFilterV2(providerManager);
        return robotFilterV2;
    }

    @Bean
    UserDetailsService userDetailsService() {
        return new InMemoryUserDetailsManager(
                User
                        .withUsername(USERNAME_USER)
                        .password(PASSWORD)
                        .authorities(ROLE_USER)
                        .build());
    }

    @Bean
    ApplicationListener<AuthenticationSuccessEvent> successListener() {
        return new MyAuthenticationSuccessListener();
    }

}
