package ibs124.spring_security_demystified.filter;

import static ibs124.spring_security_demystified.filter.RobotConstant.*;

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

        // 0. Filter responsibility decision
        if (!this.isResponsibleFor(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 1. Authentiaction decision
        var password = request.getHeader(ROBOT_HEADER);

        if (password == null || !password.equals(ROBOT_PASSWORD)) {
            this.denyAuthentication(response);
            return;
        }

        this.authenticate();

        // 2. Call the filter chain
        filterChain.doFilter(request, response);
    }

    private boolean isResponsibleFor(HttpServletRequest request) {
        return Collections
                .list(request.getHeaderNames())
                .contains(ROBOT_HEADER);
    }

    private void denyAuthentication(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setCharacterEncoding(Constant.UTF8);
        response.setHeader(ROBOT_DENIED_HEADER, ROBOT_DENIED_HEADER_VALUE);
        response.getWriter().println(ROBOT_DENIED_MESSAGE);
    }

    private void authenticate() throws IOException, ServletException {
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(new RobotAuthentication());

        SecurityContextHolder.setContext(context);
    }

}
