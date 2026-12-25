package hexlet.code.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final SecretKey signingKey;
  private final long expirationMillis;

  public JwtService(
      @Value("${security.jwt.secret}") String secret,
      @Value("${security.jwt.expiration}") long expirationMillis) {
    this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.expirationMillis = expirationMillis;
  }

  public String generateToken(AppUserDetails user) {
    Instant issuedAt = Instant.now();
    return Jwts.builder()
        .subject(user.getUsername())
        .claim("userId", user.getId())
        .issuedAt(Date.from(issuedAt))
        .expiration(Date.from(issuedAt.plusMillis(expirationMillis)))
        .signWith(signingKey)
        .compact();
  }

  public String extractUsername(String token) {
    return extractClaims(token).getSubject();
  }

  public boolean isTokenValid(String token, AppUserDetails user) {
    Claims claims = extractClaims(token);
    return user.getUsername().equals(claims.getSubject())
        && user.getId().equals(claims.get("userId", Long.class));
  }

  private Claims extractClaims(String token) {
    return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
  }
}
