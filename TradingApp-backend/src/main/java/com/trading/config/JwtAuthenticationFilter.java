package com.trading.config;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import static com.trading.constants.JwtConstant.JWT_HEADER;
import static jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED;

import com.trading.security.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal( HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(JWT_HEADER);

        System.out.println("Authorization Header Present: " + (header != null));

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7).trim();

        try {
            String email = jwtService.extractEmail(token);
            String authorities = jwtService.extractAuthorities(token);

            if (!StringUtils.hasText(email)) {
                throw new IllegalArgumentException("Email missing from JWT");
            }

            List<GrantedAuthority> authoritiesList = AuthorityUtils.commaSeparatedStringToAuthorityList(authorities);

            Authentication authentication = new UsernamePasswordAuthenticationToken( email, null, authoritiesList);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            System.out.println("JWT Email: " + email);
            System.out.println("JWT Authorities: " + authoritiesList);
            System.out.println("Authenticated: " + authentication.isAuthenticated());

        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            System.out.println("JWT Validation Failed: " + e.getMessage());
            response.sendError( SC_UNAUTHORIZED, "Invalid JWT Token");
            return;
        }

        filterChain.doFilter(request, response);
    }
}