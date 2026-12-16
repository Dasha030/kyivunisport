package ua.kpi.kyivunisport.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock AppUserRepository users;
    @Mock PasswordEncoder encoder;
    @Mock TokenService tokens;

    @Test
    void successfulLoginReturnsTokenAndRole() {
        when(users.findByEmail("a@b.c")).thenReturn(Optional.of(new AppUser("a@b.c", "hash", Role.COACH)));
        when(encoder.matches("pw", "hash")).thenReturn(true);
        when(tokens.issue("a@b.c", Role.COACH)).thenReturn("tok");

        LoginResponse response = new AuthService(users, encoder, tokens).login(new LoginRequest("a@b.c", "pw"));

        assertThat(response).isEqualTo(new LoginResponse("tok", Role.COACH));
    }

    @Test
    void wrongPasswordIsRejected() {
        when(users.findByEmail("a@b.c")).thenReturn(Optional.of(new AppUser("a@b.c", "hash", Role.COACH)));
        when(encoder.matches("bad", "hash")).thenReturn(false);

        assertThatThrownBy(() -> new AuthService(users, encoder, tokens).login(new LoginRequest("a@b.c", "bad")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void unknownUserIsRejected() {
        when(users.findByEmail("x@y.z")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new AuthService(users, encoder, tokens).login(new LoginRequest("x@y.z", "pw")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
