package com.github.mariocalin.blablakar.core.auth.infrastructure.jwt;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

import com.github.mariocalin.blablakar.core.user.infrastructure.SpringUserSubject;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;

public class TokenProvider {

  private final String jwtSecret;

  private final long jwtExpirationMs;

  public TokenProvider(final String jwtSecret, final long jwtExpirationMs) {
    this.jwtSecret = jwtSecret;
    this.jwtExpirationMs = jwtExpirationMs;
  }

  public String generateToken(final Authentication authentication) {
    final SpringUserSubject userDetails = (SpringUserSubject) authentication.getPrincipal();
    final Date now = new Date();
    final Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

    return Jwts.builder().setSubject(userDetails.getUserId()).setIssuedAt(new Date()).setExpiration(expiryDate)
        .signWith(getSigningKey(), SignatureAlgorithm.HS256).compact();
  }

  public String getUserIdFromToken(final String token) {
    return extractClaim(token, Claims::getSubject);
  }

  private Claims extractAllClaims(final String token) {
    return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody();
  }

  private <T> T extractClaim(final String token, final Function<Claims, T> claimsResolvers) {
    final Claims claims = extractAllClaims(token);
    return claimsResolvers.apply(claims);
  }

  public boolean validateToken(final String authToken) {
    final var expirationDate = extractExpiration(authToken);

    return expirationDate.after(new Date());
  }

  private Date extractExpiration(final String token) {
    return extractClaim(token, Claims::getExpiration);
  }

  private Key getSigningKey() {
    final byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
    return Keys.hmacShaKeyFor(keyBytes);
  }
}
