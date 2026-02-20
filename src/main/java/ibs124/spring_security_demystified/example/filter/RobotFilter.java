package ibs124.spring_security_demystified.example.filter;

import static ibs124.spring_security_demystified.core.Constant.ROBOT_HEADER;
import static ibs124.spring_security_demystified.core.Constant.ROBOT_PASSWORDS;
import static ibs124.spring_security_demystified.core.Constant.UTF8;
import static ibs124.spring_security_demystified.core.Constant.HEADER_CONTENT_TYPE;
import static ibs124.spring_security_demystified.core.Constant.HEADER_CONTENT_TYPE_TEXT;
import static ibs124.spring_security_demystified.core.Constant.ROBOT_DENIED;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RobotFilter extends OncePerRequestFilter {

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

        boolean passwordIsValid = password != null
                && Arrays.asList(ROBOT_PASSWORDS).contains(password);

        if (passwordIsValid) {
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            RobotAuthentication auth = RobotAuthentication.authenticated(password);
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            filterChain.doFilter(request, response);
        } else {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setCharacterEncoding(UTF8);
            response.setHeader(HEADER_CONTENT_TYPE, HEADER_CONTENT_TYPE_TEXT);
            response.getWriter().println(ROBOT_DENIED);
        }
    }
}
