package ua.kpi.kyivunisport.auth;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** FR-01: вхід за e-mail і паролем. */
@Service
public class AuthService {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(AppUserRepository users, PasswordEncoder encoder, TokenService tokens) {
        this.users = users;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public LoginResponse login(LoginRequest request) {
        AppUser user = users.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Невірна пошта або пароль"));
        if (!encoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Невірна пошта або пароль");
        }
        return new LoginResponse(tokens.issue(user.getEmail(), user.getRole()), user.getRole());
    }
}
