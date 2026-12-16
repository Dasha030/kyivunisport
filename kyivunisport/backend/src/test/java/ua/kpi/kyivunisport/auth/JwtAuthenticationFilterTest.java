package ua.kpi.kyivunisport.auth;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthenticationFilterTest {
    private final JwtTokenService tokens = new JwtTokenService("filter-test-secret-filter-test-secret-12", 60);
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokens);

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private Authentication run(String authorizationHeader) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (authorizationHeader != null) {
            request.addHeader("Authorization", authorizationHeader);
        }
        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Test
    void validTokenAuthenticatesUserWithRoleAuthority() throws Exception {
        Authentication auth = run("Bearer " + tokens.issue("ref@test.local", Role.REFEREE));
        assertThat(auth).isNotNull();
        assertThat(auth.getName()).isEqualTo("ref@test.local");
        assertThat(auth.getAuthorities().stream().map(Object::toString).toList()).containsExactly("ROLE_REFEREE");
    }

    @Test
    void requestWithoutHeaderStaysAnonymous() throws Exception {
        assertThat(run(null)).isNull();
    }

    @Test
    void garbageTokenStaysAnonymous() throws Exception {
        assertThat(run("Bearer not-a-jwt")).isNull();
    }
}
