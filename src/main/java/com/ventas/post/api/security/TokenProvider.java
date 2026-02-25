package com.ventas.post.api.security;



import com.ventas.post.api.JWTProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TokenProvider {
    private final SecretKey secretKey;
    private final JwtParser jwtParser;
    private final long tokenValidityInSeconds;

    //aqui creamos constructor para pode rinyectar los properties


    public TokenProvider(JWTProperties jwtProperties) {
        byte[] secretBytes = Decoders.BASE64.decode(jwtProperties.getSecret());
        secretKey = Keys.hmacShaKeyFor(secretBytes);
        jwtParser = Jwts.parserBuilder().setSigningKey(secretKey).build();
        tokenValidityInSeconds = jwtProperties.getTokenValidityInSeconds();
    }

    // This method is creating a JWT (JSON Web Token) based on the authentication information provided.
    // It sets the subject of the token to the name of the authenticated user, adds a claim for the
    // user's role(s), signs the token using a secret key, and sets an expiration date for the token.
    // The `tokenValidityInSeconds` variable determines how long the token will be valid for.
    public String createToken(Authentication authentication) {
        long now = new Date().getTime();
        Date expirationDate = new Date(now + (tokenValidityInSeconds * 1_000));
        String role = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        return Jwts
                .builder()
                .setSubject(authentication.getName())
                .claim("auth", role)
                .signWith(secretKey, SignatureAlgorithm.HS512)
                .setExpiration(expirationDate)
                .compact();
    }

    public Authentication getAuthentication(String token) {
        Claims claims = jwtParser.parseClaimsJws(token).getBody();

        List<SimpleGrantedAuthority> authorities = Arrays
                .stream(claims.get("auth").toString().split(","))
                .filter(auth -> !auth.trim().isEmpty())
                .map(SimpleGrantedAuthority::new)
                .toList();

        User principal = new User(claims.getSubject(), "", authorities);
        return new UsernamePasswordAuthenticationToken(principal, token, authorities);
    }

    public boolean validateToken(String token) {
        try {
            jwtParser.parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }



}
