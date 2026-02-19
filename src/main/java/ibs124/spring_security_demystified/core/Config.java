package ibs124.spring_security_demystified.core;

import static ibs124.spring_security_demystified.core.Constant.*;
import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import ibs124.spring_security_demystified.example.authentication_provider.AuthenticationProviderImpl;
import ibs124.spring_security_demystified.example.authentication_provider.AuthenticationSuccessListenerImpl;
import ibs124.spring_security_demystified.example.filter.FilterImpl;

@Configuration
@EnableWebSecurity
public class Config {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) {
        return httpSecurity
                .authorizeHttpRequests(x -> x
                        .requestMatchers(URL_PUBLIC).permitAll()
                        .anyRequest().authenticated())
                .formLogin(withDefaults())
                .oauth2Login(withDefaults())
                .addFilterBefore(new FilterImpl(), UsernamePasswordAuthenticationFilter.class)
                .authenticationProvider(new AuthenticationProviderImpl())
                .build();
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
        return new AuthenticationSuccessListenerImpl();
    }
}
