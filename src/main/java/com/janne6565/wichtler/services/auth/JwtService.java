package com.janne6565.wichtler.services.auth;

import com.janne6565.wichtler.configuration.WichtlerProperties;
import com.janne6565.wichtler.entity.AdminUserEntity;
import com.janne6565.wichtler.entity.MemberEntity;
import com.janne6565.wichtler.model.core.PrincipalKind;
import com.janne6565.wichtler.model.core.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

/**
 * Mints and validates the app's own tokens. Access tokens are claim-rich so the client knows who
 * it is without a round trip; refresh tokens carry only what is needed to mint the next one.
 */
@Service
public class JwtService {

    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String CLAIM_TOKEN_VERSION = "tokenVersion";
    private static final String CLAIM_KIND = "kind";
    private static final String CLAIM_NAME = "name";
    private static final String CLAIM_SESSION_ID = "sessionId";
    private static final String CLAIM_MUST_CHANGE_PASSWORD = "mustChangePassword";

    private final SecretKey key;
    private final WichtlerProperties.Jwt properties;

    public JwtService(WichtlerProperties properties) {
        this.properties = properties.jwt();
        this.key = Keys.hmacShaKeyFor(this.properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String issueAccessToken(AdminUserEntity admin) {
        return base(admin.getId(), PrincipalKind.ADMIN, TokenType.ACCESS, admin.getTokenVersion(), properties.accessTokenTtl())
                .claim(CLAIM_NAME, admin.getDisplayName())
                .compact();
    }

    public String issueAccessToken(MemberEntity member) {
        return base(member.getId(), PrincipalKind.MEMBER, TokenType.ACCESS, member.getTokenVersion(), properties.accessTokenTtl())
                .claim(CLAIM_NAME, member.getDisplayName())
                .claim(CLAIM_SESSION_ID, member.getSession().getId().toString())
                .claim(CLAIM_MUST_CHANGE_PASSWORD, member.isMustChangePassword())
                .compact();
    }

    public String issueRefreshToken(AdminUserEntity admin) {
        return base(admin.getId(), PrincipalKind.ADMIN, TokenType.REFRESH, admin.getTokenVersion(), properties.refreshTokenTtl())
                .compact();
    }

    public String issueRefreshToken(MemberEntity member) {
        return base(member.getId(), PrincipalKind.MEMBER, TokenType.REFRESH, member.getTokenVersion(), properties.refreshTokenTtl())
                .compact();
    }

    public Duration refreshTokenTtl() {
        return properties.refreshTokenTtl();
    }

    /** Empty for anything that fails to parse, is expired, or is of the wrong type. */
    public Optional<ParsedToken> parse(String token, TokenType expected) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            if (!expected.name().equals(claims.get(CLAIM_TOKEN_TYPE, String.class))) {
                return Optional.empty();
            }
            Integer version = claims.get(CLAIM_TOKEN_VERSION, Integer.class);
            return Optional.of(new ParsedToken(
                    PrincipalKind.valueOf(claims.get(CLAIM_KIND, String.class)),
                    UUID.fromString(claims.getSubject()),
                    version == null ? -1 : version));
        } catch (JwtException | IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }
    }

    private JwtBuilder base(UUID subject, PrincipalKind kind, TokenType type, int version, Duration ttl) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(subject.toString())
                .claim(CLAIM_TOKEN_TYPE, type.name())
                .claim(CLAIM_KIND, kind.name())
                .claim(CLAIM_TOKEN_VERSION, version)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key);
    }

    public record ParsedToken(PrincipalKind kind, UUID subject, int tokenVersion) {}
}
