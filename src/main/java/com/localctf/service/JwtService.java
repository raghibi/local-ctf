package com.localctf.service;

import com.localctf.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtService {
    // Ideally stored in an environment variable
    private static final String SECRET = "thisIsAVerySecretKeyThatNeedsToBeLongEnoughForHS256AndItShouldNotBeHardcoded";
    private static final Key SIGNING_KEY = Keys.hmacShaKeyFor(SECRET.getBytes());

    // Token validity in ms (e.g., 24 hours)
    private static final long JWT_TOKEN_VALIDITY = 24 * 60 * 60 * 1000;

    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("id", user.getId());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY))
                .signWith(SIGNING_KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }

    // In a real case, this would hit the DB to get the full user based on the
    // username.
    // By diagram, it returns User object. Let's create a proxy user with data from
    // token.
    public User extractUser(String token) {
        Claims claims = extractAllClaims(token);
        User user = new User();
        user.setUsername(claims.getSubject());
        Integer id = claims.get("id", Integer.class);
        if (id != null) {
            user.setId(id);
        }
        return user;
    }

    private String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SIGNING_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
