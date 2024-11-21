package com.coralpay.jcard.config;

import com.coralpay.jcard.model.ResponseHeader;
import com.coralpay.jcard.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private AuthService authService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain
    ) throws ServletException, IOException {

        String requestPath = request.getRequestURI();
        if (requestPath.equals("/authenticate")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");
        String jwt = null;
        String clientId = null;

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            jwt = authHeader.substring(7);
            clientId = authService.extractClientId(jwt);

            // Validate the token
            if (clientId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
               var valid = authService.isTokenValid(jwt, clientId);
                if (authService.isTokenValid(jwt, clientId)) {
                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(clientId, null, List.of());
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                }
            }
        } catch (Exception e) {
            this.writeErrorResponse(response, "Invalid or expired token", HttpStatus.UNAUTHORIZED.value());
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeErrorResponse(HttpServletResponse response, String debugMessage, int httpStatus) {
        try {
            ResponseHeader responseHeader = new ResponseHeader();
            responseHeader.setResponseMessage(debugMessage);
            response.setStatus(httpStatus);
            response.setContentType("application/json");
            ObjectMapper mapper = new ObjectMapper();
            PrintWriter out = response.getWriter();
            out.write(mapper.writeValueAsString(responseHeader));
        } catch (Exception e) {
            logger.error("Error writing response", e);
        }
    }
}
