package com.bookapi.main.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Creates signed JWT access tokens and exposes their configured lifetime. */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final Duration expiration;

    /** Sets up token signing and rejects a zero or negative token lifetime. */
    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.expiration:PT1H}") Duration expiration
    ) {
        if (expiration.isZero() || expiration.isNegative()) {
            throw new IllegalArgumentException("JWT expiration must be positive");
        }
        this.jwtEncoder = jwtEncoder;
        this.expiration = expiration;
    }

    /** Issues a signed token identifying a reader by their database ID and email. */
    public String issueToken(Long userId, String email) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("bookapi")
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .subject(userId.toString())
                .claim("email", email)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    /** Returns the configured token lifetime in whole seconds. */
    public long expirationSeconds() {
        return expiration.toSeconds();
    }
}
