package com.villanidarius.rateyourbook.security;

import com.villanidarius.rateyourbook.token.TokenRepo;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final TokenRepo tokenRepo;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException{
        //extracts the auth from the header tomcat parsed
        final String authHeader = request.getHeader("Authorization");

        //if there is no header or the auth is not a bearer type it passes to the next filter
        if (authHeader == null || !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request,response);
            return;
        }
        try {
            //removes the bearer part thus keeping the token only
            final String jwtToken = authHeader.substring(7);
            final String username = jwtService.extractUsername(jwtToken);//gets username from payload

            //if there is a name and the req is not authorized
            if(username != null && SecurityContextHolder.getContext().getAuthentication() == null){
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username); //gets the user
                //checks if the token is issued by the app, and it's not expired or revoked
                var isTokenValid = tokenRepo.findByToken(jwtToken)
                        .map(t -> !t.isExpired() && !t.isRevoked())
                        .orElse(false);
                if(jwtService.isTokenValid(jwtToken,userDetails) && isTokenValid){
                    //build the authentication object
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    //attach details
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    SecurityContextHolder.getContext().setAuthentication(authToken);//authenticates the user
                }
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            //expired or malformed token, or deleted user: continue as not logged in
            logger.debug("Rejected JWT", e);
        }
        filterChain.doFilter(request,response); //next filter
    }
}
