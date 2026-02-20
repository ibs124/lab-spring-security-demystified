package ibs124.spring_security_demystified.example.authentication_provider;

import static ibs124.spring_security_demystified.core.Constant.ROBOT_HEADER;
import static ibs124.spring_security_demystified.core.Constant.UTF8;
import static ibs124.spring_security_demystified.core.Constant.HEADER_CONTENT_TYPE;
import static ibs124.spring_security_demystified.core.Constant.HEADER_CONTENT_TYPE_TEXT;
import static ibs124.spring_security_demystified.core.Constant.ROBOT_DENIED;

import java.io.IOException;
import java.util.Collections;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import ibs124.spring_security_demystified.example.filter.RobotAuthentication;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RobotFilterV2 extends OncePerRequestFilter {

    private final AuthenticationManager authenticationManager;

    public RobotFilterV2(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        boolean thisFilterIsResponsible = Collections
                .list(request.getHeaderNames())
                .contains(ROBOT_HEADER);

        if (thisFilterIsResponsible == false) {
            filterChain.doFilter(request, response);
            return;
        }

        String password = request.getHeader(ROBOT_HEADER);
        RobotAuthentication authRequest = RobotAuthentication.unauthenticated(password);

        try {
            Authentication authResponse = this.authenticationManager
                    .authenticate(authRequest);

            SecurityContext newContext = SecurityContextHolder.createEmptyContext();
            newContext.setAuthentication(authResponse);
            SecurityContextHolder.setContext(newContext);

            filterChain.doFilter(request, response);

            return;

        } catch (AuthenticationException error) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setCharacterEncoding(UTF8);
            response.setHeader(HEADER_CONTENT_TYPE, HEADER_CONTENT_TYPE_TEXT);
            response.getWriter().println(ROBOT_DENIED);
        }
    }
}
