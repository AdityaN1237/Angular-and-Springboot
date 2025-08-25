package New_Project.Crud_Operations.modules.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    private final Key key;
    private final long accessTokenMillis;
    private final long refreshTokenMillis;

    public JwtUtil(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.accessTokenValidityMs}") long accessTokenMillis,
            @Value("${app.jwt.refreshTokenValidityMs}") long refreshTokenMillis
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.accessTokenMillis = accessTokenMillis;
        this.refreshTokenMillis = refreshTokenMillis;
    }

    public String generateAccessToken(String subject, Long userId) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(accessTokenMillis);
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(subject)
                .claim("uid", userId)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(String subject, Long userId) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(refreshTokenMillis);
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(subject)
                .claim("uid", userId)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Jws<Claims> parseClaims(String token) throws JwtException {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
    }

    public Date getExpiryDateFromToken(String token) {
        return parseClaims(token).getBody().getExpiration();
    }
}
