package ua.kpi.kyivunisport.auth;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenServiceTest {
    private static final String SECRET = "unit-test-secret-unit-test-secret-1234";

    @Test
    void issuedTokenCarriesSubjectAndRole() {
        JwtTokenService service = new JwtTokenService(SECRET, 60);
        TokenClaims claims = service.parse(service.issue("coach@test.local", Role.COACH));
        assertThat(claims.subject()).isEqualTo("coach@test.local");
        assertThat(claims.role()).isEqualTo(Role.COACH);
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtTokenService service = new JwtTokenService(SECRET, 60);
        String token = service.issue("a@b.c", Role.ADMIN);
        assertThatThrownBy(() -> service.parse(token + "x")).isInstanceOf(RuntimeException.class);
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String foreign = new JwtTokenService("another-secret-another-secret-1234567", 60).issue("a@b.c", Role.ADMIN);
        JwtTokenService service = new JwtTokenService(SECRET, 60);
        assertThatThrownBy(() -> service.parse(foreign)).isInstanceOf(RuntimeException.class);
    }

    @Test
    void expiredTokenIsRejected() {
        JwtTokenService service = new JwtTokenService(SECRET, -1);
        String expired = service.issue("a@b.c", Role.PLAYER);
        assertThatThrownBy(() -> service.parse(expired)).isInstanceOf(RuntimeException.class);
    }
}
