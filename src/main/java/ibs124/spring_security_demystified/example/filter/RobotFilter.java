package ibs124.spring_security_demystified.example.filter;

import java.io.IOException;
import java.util.Collections;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import ibs124.spring_security_demystified.core.Constant;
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

        if (!this.isResponsibleFor(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        var password = request.getHeader(Constant.ROBOT_HEADER);

        if (password == null || !password.equals(Constant.ROBOT_PASSWORD)) {
            this.denyAuthentication(response);
            return;
        }

        this.authenticate();

        filterChain.doFilter(request, response);
    }

    private boolean isResponsibleFor(HttpServletRequest request) {
        return Collections
                .list(request.getHeaderNames())
                .contains(Constant.ROBOT_HEADER);
    }

    private void denyAuthentication(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setCharacterEncoding(Constant.UTF8);
        response.setHeader(Constant.HEADER_CONTENT_TYPE, Constant.HEADER_CONTENT_TYPE_TEXT);
        response.getWriter().println(Constant.ROBOT_DENIED);
    }

    private void authenticate() throws IOException, ServletException {
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(RobotAuthentication.authenticated(Constant.ROBOT_PASSWORD));

        SecurityContextHolder.setContext(context);
    }

}
