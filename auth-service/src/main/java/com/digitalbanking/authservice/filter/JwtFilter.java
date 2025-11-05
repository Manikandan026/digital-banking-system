package com.digitalbanking.authservice.filter;

import com.digitalbanking.authservice.service.UserDetailsServiceImpl;
import com.digitalbanking.authservice.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;


    public JwtFilter(JwtUtil jwtUtil, UserDetailsServiceImpl userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
           String header = request.getHeader("Authorization");
           if(StringUtils.hasText(header) && header.startsWith("Bearer ")){
               String token = header.substring(7);
               if(jwtUtil.validateToken(token)){
                   String username = jwtUtil.extractUsername(token);
                   UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                   var auth = new UsernamePasswordAuthenticationToken(
                           userDetails, null, userDetails.getAuthorities());
                   SecurityContextHolder.getContext().setAuthentication(auth);
               }
           }
           filterChain.doFilter(request, response);
    }
}
