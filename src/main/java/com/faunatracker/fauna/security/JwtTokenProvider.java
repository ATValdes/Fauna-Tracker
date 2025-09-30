package com.faunatracker.fauna.security;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;


@Component
public class JwtTokenProvider {

    // Habria que sacar la clave del codigo y tomarlo de las variables de entorno
    private final String secretKey = "saldjasdlkjasdlkasjdlaskdjsdlkjasdlkasjdlaskdjasdlkjasd";
    private final long validityInMilliseconds = 3600000; // 1 hour
    private final long refreshExpirationMs = 7 * 24 * 60 * 60 * 1000; // 7 dias

    private Key key;

    @PostConstruct
    protected void init() {
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes());
    }
    
    public String createToken(String username, List<String> roles){
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + validityInMilliseconds);
        String rolesString = roles.stream().collect(Collectors.joining(","));

        return Jwts.builder()
                .setSubject(username)
                .claim("roles", rolesString)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jws<Claims> claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);

            return !claims.getBody().getExpiration().before(new Date());
        } catch (SecurityException | MalformedJwtException e) {
            // Token con firma invalida o corrupto
            throw new JwtException("Invalid JWT Token");
        } catch (ExpiredJwtException e) {
            // Token expirado
            throw new JwtException("Expired JWT Token");
        } catch (UnsupportedJwtException e) {
            // Token con formato no soportado
            throw new JwtException("JWT Token not supported");
        } catch (IllegalArgumentException e) {
            // Token vacio o mal formado
            throw new JwtException("Invalid or empty JWT Token");
        }
    }

    public List<String> getRolesFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        String rolesString = claims.get("roles", String.class);
        return List.of(rolesString.split(","));
    }

    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    // Para implementar el refresh token eventualmente
    public String createRefreshToken(String username) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + refreshExpirationMs); // ej. 7 días

    return Jwts.builder()
        .setSubject(username)
        .setIssuedAt(now)
        .setExpiration(expiryDate)
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
    }
}