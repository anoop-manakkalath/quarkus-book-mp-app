package com.app.book.service;

import com.app.book.model.User;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TokenService {

    public String generateToken(User user) {
        return Jwt.issuer("https://authbook.dev")
                .upn(user.username())
                .subject(user.username())
                .groups(user.roles())
                .expiresIn(3600) // 1 hour expiration in seconds
                .sign();
    }
}
