package com.villanidarius.rateyourbook.security;

import com.villanidarius.rateyourbook.token.TokenRepo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class Logout implements LogoutHandler {
    private final TokenRepo tokenRepository;

    @Override
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        final String authHeader = request.getHeader("Authorization"); //gets the auth from the tomcat header
        final String jwt;
        if (authHeader == null ||!authHeader.startsWith("Bearer ")) {
            return;
        }
        jwt = authHeader.substring(7);
        var storedToken = tokenRepository.findByToken(jwt)
                .orElse(null);
        //only a valid token can log the user out
        if (storedToken == null || storedToken.isExpired() || storedToken.isRevoked()) {
            return;
        }
        //revokes every valid token of the user, logging them out on all devices
        var validUserTokens = tokenRepository.findAllValidTokenByUser(storedToken.getUser().getId());
        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
        SecurityContextHolder.clearContext();
    }
}
