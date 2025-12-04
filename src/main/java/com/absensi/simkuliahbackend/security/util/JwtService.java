package com.absensi.simkuliahbackend.security.util;

import com.absensi.simkuliahbackend.model.entity.User;
import com.absensi.simkuliahbackend.repository.UserRepository;
import com.absensi.simkuliahbackend.security.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Component
@Slf4j
public class JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey key;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secretKey()));
    }

    public String generateToken(User user){
        var now = Instant.now();
        var expirationTime = now.plus(jwtProperties.jwtExpiration());

        return Jwts.builder()
            .signWith(key)
            .expiration(Date.from(expirationTime))
            .subject(user.getIdentifierNumber().toString())
            .issuedAt(Date.from(now))
            .claims(Map.of(
                "identifierNumber", user.getIdentifierNumber(),
                "email", user.getEmail(),
                "role", user.getRoles().name()
            ))
            .compact();
    }

    public String extractToken(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, UserDetails userDetails){
        final String subject = extractToken(token);
        return (subject.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token){
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final var claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
