package features.insurancepolicy.application.config;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Test JWT decoder that parses tokens in the format "sub=username;roles=ROLE1,ROLE2".
 * No cryptographic verification — for tests only.
 */
public class TestJwtDecoder implements JwtDecoder {

    @Override
    public Jwt decode(String token) throws JwtException {
        String sub = "test-user";
        List<String> roles = List.of("ADMIN");

        for (String part : token.split(";")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2) {
                switch (kv[0]) {
                    case "sub" -> sub = kv[1];
                    case "roles" -> roles = List.of(kv[1].split(","));
                }
            }
        }

        Instant now = Instant.now();
        return Jwt.withTokenValue(token)
                .header("alg", "none")
                .subject(sub)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .claim("realm_access", Map.of("roles", roles))
                .build();
    }
}
