package ru.diasoft.library.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.diasoft.library.exception.JwtAuthenticationException;
import ru.diasoft.library.service.JwtService;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            final String jwt = authHeader.substring(7);
            authenticateUser(jwt, request);
        } catch (JwtAuthenticationException jwtAuthenticationException) {
            SecurityContextHolder.clearContext();
            logger.error("JWT authentication failed: {}", jwtAuthenticationException.getMessage());
            throw jwtAuthenticationException;
        } catch (Exception exception) {
            SecurityContextHolder.clearContext();
            logger.error("Unexpected error during JWT authentication", exception);
            throw JwtAuthenticationException.validationFailed();
        }

        filterChain.doFilter(request, response);
    }

    private void authenticateUser(String jwt, HttpServletRequest request) {
        String username;
        try {
            username = jwtService.extractUsername(jwt);
        } catch (ExpiredJwtException expiredJwtException) {
            throw JwtAuthenticationException.expiredToken();
        } catch (MalformedJwtException malformedJwtException) {
            throw JwtAuthenticationException.malformedToken();
        } catch (Exception exception) {
            throw JwtAuthenticationException.invalidToken();
        }

        if (username == null || SecurityContextHolder.getContext().getAuthentication() != null) {
            return;
        }

        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException usernameNotFoundException) {
            throw JwtAuthenticationException.userNotFound();
        }

        try {
            if (!jwtService.validateToken(jwt, userDetails)) {
                throw JwtAuthenticationException.invalidToken();
            }
        } catch (JwtAuthenticationException jwtAuthenticationException) {
            throw jwtAuthenticationException;
        } catch (Exception exception) {
            throw JwtAuthenticationException.validationFailed();
        }

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);

        logger.debug("Successfully authenticated user: {}", username);
    }
}